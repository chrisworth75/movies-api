package com.movies.api.repository.primary;

import com.movies.api.model.primary.MovieMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieMetadataRepository extends JpaRepository<MovieMetadata, Long> {

    Optional<MovieMetadata> findByImdbId(String imdbId);

    List<MovieMetadata> findByImdbIdIn(List<String> imdbIds);

    boolean existsByImdbId(String imdbId);
}
