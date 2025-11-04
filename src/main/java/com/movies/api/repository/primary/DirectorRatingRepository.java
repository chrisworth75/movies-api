package com.movies.api.repository.primary;

import com.movies.api.model.primary.DirectorRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DirectorRatingRepository extends JpaRepository<DirectorRating, Long> {

    /**
     * Find all directors rated above a minimum threshold
     */
    List<DirectorRating> findByRatingGreaterThanEqual(Double minRating);

    /**
     * Find a specific director rating by IMDB person ID
     */
    Optional<DirectorRating> findByImdbPersonId(String imdbPersonId);

    /**
     * Check if a director has been rated
     */
    boolean existsByImdbPersonId(String imdbPersonId);
}
