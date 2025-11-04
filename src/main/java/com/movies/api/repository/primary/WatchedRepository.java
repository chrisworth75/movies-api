package com.movies.api.repository.primary;

import com.movies.api.model.primary.Watched;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatchedRepository extends JpaRepository<Watched, Long> {

    /**
     * Find all watched movies with personal ratings
     */
    List<Watched> findByPersonalRatingIsNotNull();

    /**
     * Find watched entry by IMDB ID
     */
    Optional<Watched> findByImdbId(String imdbId);

    /**
     * Check if a movie has been watched
     */
    boolean existsByImdbId(String imdbId);

    /**
     * Find all rewatched movies
     */
    List<Watched> findByRewatchTrue();

    /**
     * Find all ranked movies ordered by ranking
     */
    List<Watched> findByRankingIsNotNullOrderByRankingAsc();
}
