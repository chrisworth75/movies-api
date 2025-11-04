package com.movies.api.repository.primary;

import com.movies.api.model.primary.ActorRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActorRatingRepository extends JpaRepository<ActorRating, Long> {

    /**
     * Find all actors rated above a minimum threshold
     */
    List<ActorRating> findByRatingGreaterThanEqual(Double minRating);

    /**
     * Find a specific actor rating by IMDB person ID
     */
    Optional<ActorRating> findByImdbPersonId(String imdbPersonId);

    /**
     * Check if an actor has been rated
     */
    boolean existsByImdbPersonId(String imdbPersonId);
}
