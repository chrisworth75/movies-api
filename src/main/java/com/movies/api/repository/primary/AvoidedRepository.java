package com.movies.api.repository.primary;

import com.movies.api.model.primary.Avoided;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AvoidedRepository extends JpaRepository<Avoided, Long> {

    /**
     * Find avoided entry by IMDB ID
     */
    Optional<Avoided> findByImdbId(String imdbId);

    /**
     * Check if a movie is on the avoided list
     */
    boolean existsByImdbId(String imdbId);
}
