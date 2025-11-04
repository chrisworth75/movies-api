package com.movies.api.controller;

import com.movies.api.dto.ActorRatingRequest;
import com.movies.api.model.primary.ActorRating;
import com.movies.api.repository.primary.ActorRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actor-ratings")
@CrossOrigin(origins = "*")
public class ActorRatingController {

    @Autowired
    private ActorRatingRepository actorRatingRepository;

    /**
     * GET /api/actor-ratings - Get all actor ratings
     */
    @GetMapping
    public ResponseEntity<List<ActorRating>> getAllActorRatings() {
        return ResponseEntity.ok(actorRatingRepository.findAll());
    }

    /**
     * GET /api/actor-ratings/{imdbPersonId} - Get specific actor rating
     */
    @GetMapping("/{imdbPersonId}")
    public ResponseEntity<ActorRating> getActorRating(@PathVariable String imdbPersonId) {
        return actorRatingRepository.findByImdbPersonId(imdbPersonId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/actor-ratings - Create or update actor rating
     */
    @PostMapping
    public ResponseEntity<ActorRating> rateActor(@RequestBody ActorRatingRequest request) {
        ActorRating actorRating = actorRatingRepository
                .findByImdbPersonId(request.imdbPersonId())
                .orElse(new ActorRating());

        actorRating.setImdbPersonId(request.imdbPersonId());
        actorRating.setRating(request.rating());
        actorRating.setNotes(request.notes());

        ActorRating saved = actorRatingRepository.save(actorRating);
        return ResponseEntity.ok(saved);
    }

    /**
     * DELETE /api/actor-ratings/{id} - Delete actor rating
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActorRating(@PathVariable Long id) {
        if (actorRatingRepository.existsById(id)) {
            actorRatingRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/actor-ratings/favorites - Get highly rated actors
     */
    @GetMapping("/favorites")
    public ResponseEntity<List<ActorRating>> getFavoriteActors(
            @RequestParam(defaultValue = "7.0") Double minRating
    ) {
        return ResponseEntity.ok(
                actorRatingRepository.findByRatingGreaterThanEqual(minRating)
        );
    }
}
