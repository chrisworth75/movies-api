package com.movies.api.repository.secondary;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Custom repository for complex IMDB queries using raw SQL
 * This is more efficient than JPA for complex joins and aggregations
 */
@Repository
public class ImdbQueryRepository {

    @Autowired
    @Qualifier("secondaryJdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    /**
     * Find movie candidates that feature favorite actors
     * Returns a limited set for scoring
     */
    public List<Map<String, Object>> findCandidatesWithFavoriteActors(List<String> actorIds, int limit) {
        if (actorIds.isEmpty()) {
            return List.of();
        }

        String placeholders = String.join(",", actorIds.stream().map(id -> "?").toList());

        String sql = """
            SELECT DISTINCT
                tb.tconst,
                tb.primary_title,
                tb.start_year,
                tb.genres,
                tr.average_rating,
                tr.num_votes,
                COUNT(DISTINCT tp.nconst) as favorite_actor_count
            FROM title_basics tb
            JOIN title_principals tp ON tb.tconst = tp.tconst
            LEFT JOIN title_ratings tr ON tb.tconst = tr.tconst
            WHERE tp.nconst IN (%s)
                AND tp.category IN ('actor', 'actress')
                AND tb.title_type = 'movie'
                AND tb.is_adult = false
            GROUP BY tb.tconst, tb.primary_title, tb.start_year, tb.genres, tr.average_rating, tr.num_votes
            ORDER BY favorite_actor_count DESC, tr.average_rating DESC NULLS LAST
            LIMIT ?
            """.formatted(placeholders);

        Object[] params = new Object[actorIds.size() + 1];
        for (int i = 0; i < actorIds.size(); i++) {
            params[i] = actorIds.get(i);
        }
        params[actorIds.size()] = limit;

        return jdbcTemplate.queryForList(sql, params);
    }

    /**
     * Find movie candidates that feature favorite directors
     */
    public List<Map<String, Object>> findCandidatesWithFavoriteDirectors(List<String> directorIds, int limit) {
        if (directorIds.isEmpty()) {
            return List.of();
        }

        String placeholders = String.join(",", directorIds.stream().map(id -> "?").toList());

        String sql = """
            SELECT DISTINCT
                tb.tconst,
                tb.primary_title,
                tb.start_year,
                tb.genres,
                tr.average_rating,
                tr.num_votes
            FROM title_basics tb
            JOIN title_principals tp ON tb.tconst = tp.tconst
            LEFT JOIN title_ratings tr ON tb.tconst = tr.tconst
            WHERE tp.nconst IN (%s)
                AND tp.category = 'director'
                AND tb.title_type = 'movie'
                AND tb.is_adult = false
            ORDER BY tr.average_rating DESC NULLS LAST
            LIMIT ?
            """.formatted(placeholders);

        Object[] params = new Object[directorIds.size() + 1];
        for (int i = 0; i < directorIds.size(); i++) {
            params[i] = directorIds.get(i);
        }
        params[directorIds.size()] = limit;

        return jdbcTemplate.queryForList(sql, params);
    }

    /**
     * Get actors for a specific movie
     */
    public List<Map<String, Object>> getActorsForMovie(String tconst) {
        String sql = """
            SELECT nb.nconst, nb.primary_name, tp.characters
            FROM title_principals tp
            JOIN name_basics nb ON tp.nconst = nb.nconst
            WHERE tp.tconst = ?
                AND tp.category IN ('actor', 'actress')
            ORDER BY tp.ordering
            """;

        return jdbcTemplate.queryForList(sql, tconst);
    }

    /**
     * Get directors for a specific movie
     */
    public List<Map<String, Object>> getDirectorsForMovie(String tconst) {
        String sql = """
            SELECT nb.nconst, nb.primary_name
            FROM title_principals tp
            JOIN name_basics nb ON tp.nconst = nb.nconst
            WHERE tp.tconst = ?
                AND tp.category = 'director'
            ORDER BY tp.ordering
            """;

        return jdbcTemplate.queryForList(sql, tconst);
    }

    /**
     * Get full movie details including ratings
     */
    public Map<String, Object> getMovieDetails(String tconst) {
        String sql = """
            SELECT
                tb.tconst,
                tb.primary_title,
                tb.original_title,
                tb.start_year,
                tb.runtime_minutes,
                tb.genres,
                tr.average_rating,
                tr.num_votes
            FROM title_basics tb
            LEFT JOIN title_ratings tr ON tb.tconst = tr.tconst
            WHERE tb.tconst = ?
            """;

        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, tconst);
        return results.isEmpty() ? new HashMap<>() : results.get(0);
    }
}
