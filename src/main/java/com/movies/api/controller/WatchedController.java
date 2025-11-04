package com.movies.api.controller;

import com.movies.api.dto.WatchedRequest;
import com.movies.api.model.primary.Watched;
import com.movies.api.repository.primary.WatchedRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watched")
@CrossOrigin(origins = "*")
public class WatchedController {

    @Autowired
    private WatchedRepository watchedRepository;

    /**
     * GET /api/watched - Get all watched movies
     */
    @GetMapping
    public ResponseEntity<List<Watched>> getAllWatched() {
        return ResponseEntity.ok(watchedRepository.findAll());
    }

    /**
     * GET /api/watched/{imdbId} - Get watched entry by IMDB ID
     */
    @GetMapping("/{imdbId}")
    public ResponseEntity<Watched> getWatched(@PathVariable String imdbId) {
        return watchedRepository.findByImdbId(imdbId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/watched - Mark movie as watched
     */
    @PostMapping
    public ResponseEntity<Watched> markAsWatched(@RequestBody WatchedRequest request) {
        Watched watched = watchedRepository
                .findByImdbId(request.imdbId())
                .orElse(new Watched());

        watched.setImdbId(request.imdbId());
        watched.setWatchDate(request.watchDate());
        watched.setPersonalRating(request.personalRating());
        watched.setRanking(request.ranking());
        watched.setNotes(request.notes());
        watched.setRewatch(request.rewatch() != null ? request.rewatch() : false);

        Watched saved = watchedRepository.save(watched);
        return ResponseEntity.ok(saved);
    }

    /**
     * DELETE /api/watched/{id} - Delete watched entry
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWatched(@PathVariable Long id) {
        if (watchedRepository.existsById(id)) {
            watchedRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/watched/rated - Get watched movies with ratings
     */
    @GetMapping("/rated")
    public ResponseEntity<List<Watched>> getRatedMovies() {
        return ResponseEntity.ok(watchedRepository.findByPersonalRatingIsNotNull());
    }

    /**
     * GET /api/watched/rewatched - Get rewatched movies
     */
    @GetMapping("/rewatched")
    public ResponseEntity<List<Watched>> getRewatchedMovies() {
        return ResponseEntity.ok(watchedRepository.findByRewatchTrue());
    }
}
