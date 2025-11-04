package com.movies.api.repository.primary;

import com.movies.api.model.primary.Recommendation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    /**
     * Find top N recommendations that haven't been dismissed, ordered by score
     */
    List<Recommendation> findByIsDismissedFalseOrderByRecommendationScoreDesc(Pageable pageable);

    /**
     * Find a recommendation by IMDB ID
     */
    Optional<Recommendation> findByImdbId(String imdbId);

    /**
     * Check if a recommendation exists for a movie
     */
    boolean existsByImdbId(String imdbId);

    /**
     * Delete old recommendations (for cache refresh)
     */
    @Modifying
    @Query("DELETE FROM Recommendation r WHERE r.createdAt < :date")
    void deleteAllByCreatedAtBefore(LocalDateTime date);

    /**
     * Count non-dismissed recommendations
     */
    long countByIsDismissedFalse();
}
