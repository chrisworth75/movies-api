package com.movies.api.controller;

import com.movies.api.dto.WatchlistRequest;
import com.movies.api.model.primary.Watchlist;
import com.movies.api.repository.primary.WatchlistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin(origins = "*")
public class WatchlistController {

    @Autowired
    private WatchlistRepository watchlistRepository;

    /**
     * GET /api/watchlist - Get all watchlist items
     */
    @GetMapping
    public ResponseEntity<List<Watchlist>> getAllWatchlist() {
        return ResponseEntity.ok(watchlistRepository.findAllByOrderByPriorityDesc());
    }

    /**
     * GET /api/watchlist/{imdbId} - Get watchlist entry by IMDB ID
     */
    @GetMapping("/{imdbId}")
    public ResponseEntity<Watchlist> getWatchlistItem(@PathVariable String imdbId) {
        return watchlistRepository.findByImdbId(imdbId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/watchlist - Add movie to watchlist
     */
    @PostMapping
    public ResponseEntity<Watchlist> addToWatchlist(@RequestBody WatchlistRequest request) {
        Watchlist watchlist = watchlistRepository
                .findByImdbId(request.imdbId())
                .orElse(new Watchlist());

        watchlist.setImdbId(request.imdbId());
        watchlist.setPriority(request.priority());
        watchlist.setNotes(request.notes());

        Watchlist saved = watchlistRepository.save(watchlist);
        return ResponseEntity.ok(saved);
    }

    /**
     * DELETE /api/watchlist/{id} - Remove from watchlist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeFromWatchlist(@PathVariable Long id) {
        if (watchlistRepository.existsById(id)) {
            watchlistRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * GET /api/watchlist/high-priority - Get high priority items
     */
    @GetMapping("/high-priority")
    public ResponseEntity<List<Watchlist>> getHighPriorityItems(
            @RequestParam(defaultValue = "7") Integer minPriority
    ) {
        return ResponseEntity.ok(
                watchlistRepository.findByPriorityGreaterThanEqual(minPriority)
        );
    }
}
