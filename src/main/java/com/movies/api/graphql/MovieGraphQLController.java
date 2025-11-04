package com.movies.api.graphql;

import com.movies.api.dto.ImdbMovieDTO;
import com.movies.api.service.ImdbService;
import com.movies.api.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * GraphQL Controller for Movies API
 * Provides GraphQL queries and mutations for movie discovery, recommendations,
 * and user interactions (watchlist, ratings, etc.)
 */
@Controller
public class MovieGraphQLController {

    @Autowired
    private ImdbService imdbService;

    @Autowired
    private RecommendationService recommendationService;

    // ========== QUERIES ==========

    /**
     * Query: movies
     * Browse IMDB movies with pagination and filters
     */
    @QueryMapping
    public List<ImdbMovieDTO> movies(
            @Argument Integer page,
            @Argument Integer size,
            @Argument Double minRating,
            @Argument Integer minYear
    ) {
        return imdbService.getMovies(
                page != null ? page : 0,
                size != null ? size : 50,
                minRating,
                minYear
        );
    }

    /**
     * Query: searchMovies
     * Search IMDB movies by title
     */
    @QueryMapping
    public List<ImdbMovieDTO> searchMovies(@Argument String query) {
        return imdbService.searchMovies(query);
    }

    /**
     * Query: searchByActor
     * Search movies by actor name
     */
    @QueryMapping
    public List<ImdbMovieDTO> searchByActor(@Argument String name) {
        return imdbService.searchByActor(name);
    }

    /**
     * Query: movie
     * Get a single movie by IMDB ID
     */
    @QueryMapping
    public ImdbMovieDTO movie(@Argument String tconst) {
        return imdbService.getMovieByImdbId(tconst);
    }

    /**
     * Query: recommendations
     * Get personalized movie recommendations
     */
    @QueryMapping
    public List<ImdbMovieDTO> recommendations(@Argument Integer limit) {
        return recommendationService.getCachedRecommendations(
                limit != null ? limit : 20
        );
    }

    /**
     * Query: recommendationCount
     * Get count of available recommendations
     */
    @QueryMapping
    public Long recommendationCount() {
        return recommendationService.getRecommendationCount();
    }

    /**
     * Query: watchlist
     * Get user's watchlist
     */
    @QueryMapping
    public List<ImdbMovieDTO> watchlist() {
        return imdbService.getWatchlist();
    }

    /**
     * Query: watched
     * Get user's watched movies
     */
    @QueryMapping
    public List<ImdbMovieDTO> watched() {
        return imdbService.getWatched();
    }

    /**
     * Query: topRanked
     * Get user's top ranked movies
     */
    @QueryMapping
    public List<ImdbMovieDTO> topRanked() {
        return imdbService.getTopRanked();
    }

    // ========== MUTATIONS ==========

    /**
     * Mutation: addToWatchlist
     * Add a movie to user's watchlist
     */
    @MutationMapping
    public ImdbMovieDTO addToWatchlist(@Argument String tconst) {
        imdbService.addToWatchlist(tconst);
        return imdbService.getMovieByImdbId(tconst);
    }

    /**
     * Mutation: removeFromWatchlist
     * Remove a movie from user's watchlist
     */
    @MutationMapping
    public Boolean removeFromWatchlist(@Argument String tconst) {
        imdbService.removeFromWatchlist(tconst);
        return true;
    }

    /**
     * Mutation: markAsWatched
     * Mark a movie as watched with optional rating and ranking
     */
    @MutationMapping
    public ImdbMovieDTO markAsWatched(
            @Argument String tconst,
            @Argument Double rating,
            @Argument Integer ranking
    ) {
        imdbService.markAsWatched(tconst, rating, ranking);
        return imdbService.getMovieByImdbId(tconst);
    }

    /**
     * Mutation: removeFromWatched
     * Remove a movie from watched list
     */
    @MutationMapping
    public Boolean removeFromWatched(@Argument String tconst) {
        imdbService.removeFromWatched(tconst);
        return true;
    }

    /**
     * Mutation: dismissRecommendation
     * Dismiss a recommendation
     */
    @MutationMapping
    public Boolean dismissRecommendation(@Argument String tconst) {
        recommendationService.dismissRecommendation(tconst);
        return true;
    }
}
