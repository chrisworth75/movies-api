package com.movies.api.controller;

import com.movies.api.dto.ImdbMovieDTO;
import com.movies.api.service.ImdbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/imdb")
@CrossOrigin(origins = "*")
public class ImdbController {

    @Autowired
    private ImdbService imdbService;

    /**
     * GET /api/imdb/movies - Browse IMDB movies with pagination and filters
     */
    @GetMapping("/movies")
    public ResponseEntity<List<ImdbMovieDTO>> getMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Integer minYear
    ) {
        return ResponseEntity.ok(imdbService.getMovies(page, size, minRating, minYear));
    }

    /**
     * GET /api/imdb/search - Search IMDB movies by title
     */
    @GetMapping("/search")
    public ResponseEntity<List<ImdbMovieDTO>> searchMovies(
            @RequestParam String query
    ) {
        return ResponseEntity.ok(imdbService.searchMovies(query));
    }

    /**
     * GET /api/imdb/search/actor - Search movies by actor name
     */
    @GetMapping("/search/actor")
    public ResponseEntity<List<ImdbMovieDTO>> searchByActor(
            @RequestParam String name
    ) {
        return ResponseEntity.ok(imdbService.searchByActor(name));
    }

    /**
     * GET /api/imdb/top-ranked - Get user's top ranked movies
     */
    @GetMapping("/top-ranked")
    public ResponseEntity<List<ImdbMovieDTO>> getTopRanked() {
        return ResponseEntity.ok(imdbService.getTopRanked());
    }
}
