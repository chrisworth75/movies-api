package com.movies.api.controller;

import com.movies.api.dto.DirectorRatingRequest;
import com.movies.api.model.primary.DirectorRating;
import com.movies.api.repository.primary.DirectorRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/director-ratings")
@CrossOrigin(origins = "*")
public class DirectorRatingController {

    @Autowired
    private DirectorRatingRepository directorRatingRepository;

    /**
     * GET /api/director-ratings - Get all director ratings
     */
    @GetMapping
    public ResponseEntity<List<DirectorRating>> getAllDirectorRatings() {
        return ResponseEntity.ok(directorRatingRepository.findAll());
    }

    /**
     * GET /api/director-ratings/{imdbPersonId} - Get specific director rating
     */
    @GetMapping("/{imdbPersonId}")
    public ResponseEntity<DirectorRating> getDirectorRating(@PathVariable String imdbPersonId) {
        return directorRatingRepository.findByImdbPersonId(imdbPersonId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/director-ratings - Create or update director rating
     */
    @PostMapping
    public ResponseEntity<DirectorRating> rateDirector(@RequestBody DirectorRatingRequest request) {
        DirectorRating directorRating = directorRatingRepository
                .findByImdbPersonId(request.imdbPersonId())
                .orElse(new DirectorRating());

        directorRating.setImdbPersonId(request.imdbPersonId());
        directorRating.setRating(request.rating());
        directorRating.setNotes(request.notes());

        DirectorRating saved = directorRatingRepository.save(directorRating);
        return ResponseEntity.ok(saved);
    }

    /**
     * DELETE /api/director-ratings/{id} - Delete director rating
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDirectorRating(@PathVariable Long id) {
        if (directorRatingRepository.existsById(id)) {
            directorRatingRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/director-ratings/favorites - Get highly rated directors
     */
    @GetMapping("/favorites")
    public ResponseEntity<List<DirectorRating>> getFavoriteDirectors(
            @RequestParam(defaultValue = "7.0") Double minRating
    ) {
        return ResponseEntity.ok(
                directorRatingRepository.findByRatingGreaterThanEqual(minRating)
        );
    }
}
