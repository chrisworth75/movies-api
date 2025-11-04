package com.movies.api.repository.primary;

import com.movies.api.model.primary.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {

    /**
     * Find watchlist entry by IMDB ID
     */
    Optional<Watchlist> findByImdbId(String imdbId);

    /**
     * Check if a movie is on the watchlist
     */
    boolean existsByImdbId(String imdbId);

    /**
     * Find all watchlist items ordered by priority
     */
    List<Watchlist> findAllByOrderByPriorityDesc();

    /**
     * Find high priority items
     */
    List<Watchlist> findByPriorityGreaterThanEqual(Integer minPriority);
}
