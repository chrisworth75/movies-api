package com.movies.api.service;

import com.movies.api.dto.ImdbMovieDTO;
import com.movies.api.model.primary.Watched;
import com.movies.api.model.secondary.NameBasic;
import com.movies.api.model.secondary.TitleBasic;
import com.movies.api.model.secondary.TitleRating;
import com.movies.api.repository.primary.WatchedRepository;
import com.movies.api.repository.primary.WatchlistRepository;
import com.movies.api.repository.secondary.NameBasicRepository;
import com.movies.api.repository.secondary.TitleBasicRepository;
import com.movies.api.repository.secondary.TitleRatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ImdbService {

    @Autowired
    private TitleBasicRepository titleBasicRepository;

    @Autowired
    private TitleRatingRepository titleRatingRepository;

    @Autowired
    private WatchlistRepository watchlistRepository;

    @Autowired
    private WatchedRepository watchedRepository;

    @Autowired
    private OmdbService omdbService;

    @Autowired
    private NameBasicRepository nameBasicRepository;

    public List<ImdbMovieDTO> searchByActor(String actorName) {
        // Find actors matching the name (starting with)
        List<NameBasic> actors = nameBasicRepository.findByPrimaryNameStartsWithIgnoreCase(actorName);

        if (actors.isEmpty()) {
            return new ArrayList<>();
        }

        // Collect all movie IDs from known_for_titles
        Set<String> movieIds = actors.stream()
                .filter(actor -> actor.getKnownForTitles() != null)
                .flatMap(actor -> Arrays.stream(actor.getKnownForTitles().split(",")))
                .map(String::trim)
                .collect(Collectors.toSet());

        if (movieIds.isEmpty()) {
            return new ArrayList<>();
        }

        // Find the movies
        List<TitleBasic> movies = titleBasicRepository.findByTconstIn(new ArrayList<>(movieIds));

        // Get ratings, watchlist, and watched data
        Map<String, TitleRating> ratings = titleRatingRepository.findByTconstIn(new ArrayList<>(movieIds))
                .stream()
                .collect(Collectors.toMap(TitleRating::getTconst, r -> r));

        Set<String> inWatchlist = watchlistRepository.findAll().stream()
                .map(w -> w.getImdbId())
                .collect(Collectors.toSet());

        Map<String, Watched> watchedMovies = watchedRepository.findAll().stream()
                .collect(Collectors.toMap(w -> w.getImdbId(), w -> w));

        // Convert to DTOs
        return movies.stream()
                .map(movie -> {
                    ImdbMovieDTO dto = new ImdbMovieDTO();
                    dto.setTconst(movie.getTconst());
                    dto.setPrimaryTitle(movie.getPrimaryTitle());
                    dto.setOriginalTitle(movie.getOriginalTitle());
                    dto.setStartYear(movie.getStartYear());
                    dto.setRuntimeMinutes(movie.getRuntimeMinutes());
                    dto.setGenres(movie.getGenres());

                    TitleRating rating = ratings.get(movie.getTconst());
                    if (rating != null) {
                        dto.setAverageRating(rating.getAverageRating());
                        dto.setNumVotes(rating.getNumVotes());
                    }

                    dto.setInWatchlist(inWatchlist.contains(movie.getTconst()));
                    dto.setWatched(watchedMovies.containsKey(movie.getTconst()));
                    Watched watched = watchedMovies.get(movie.getTconst());
                    if (watched != null) {
                        dto.setPersonalRating(watched.getPersonalRating());
                        dto.setRanking(watched.getRanking());
                    }

                    // Skip OMDB poster fetch for performance - lazy load on frontend if needed
                    // String posterUrl = omdbService.getPosterUrl(movie.getTconst());
                    // dto.setPosterUrl(posterUrl);

                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<ImdbMovieDTO> getMovies(int page, int size, Double minRating, Integer minYear) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "startYear"));
        Page<TitleBasic> moviesPage = titleBasicRepository.findAll(pageable);
        
        List<TitleBasic> movies = moviesPage.getContent();
        
        // Filter by year if provided
        if (minYear != null) {
            movies = movies.stream()
                    .filter(m -> m.getStartYear() != null && m.getStartYear() >= minYear)
                    .collect(Collectors.toList());
        }
        
        // Get all tconsts
        Set<String> tconsts = movies.stream()
                .map(TitleBasic::getTconst)
                .collect(Collectors.toSet());
        
        // Get ratings
        Map<String, TitleRating> ratings = titleRatingRepository.findByTconstIn(List.copyOf(tconsts))
                .stream()
                .collect(Collectors.toMap(TitleRating::getTconst, r -> r));
        
        // Get watchlist status
        Set<String> inWatchlist = watchlistRepository.findAll().stream()
                .map(w -> w.getImdbId())
                .collect(Collectors.toSet());
        
        // Get watched status and personal ratings
        Map<String, Watched> watchedMovies = watchedRepository.findAll().stream()
                .collect(Collectors.toMap(w -> w.getImdbId(), w -> w));
        
        // Convert to DTOs
        return movies.stream()
                .map(movie -> {
                    ImdbMovieDTO dto = new ImdbMovieDTO();
                    dto.setTconst(movie.getTconst());
                    dto.setPrimaryTitle(movie.getPrimaryTitle());
                    dto.setOriginalTitle(movie.getOriginalTitle());
                    dto.setStartYear(movie.getStartYear());
                    dto.setRuntimeMinutes(movie.getRuntimeMinutes());
                    dto.setGenres(movie.getGenres());
                    
                    TitleRating rating = ratings.get(movie.getTconst());
                    if (rating != null) {
                        dto.setAverageRating(rating.getAverageRating());
                        dto.setNumVotes(rating.getNumVotes());
                    }

                    dto.setInWatchlist(inWatchlist.contains(movie.getTconst()));
                    dto.setWatched(watchedMovies.containsKey(movie.getTconst()));
                    Watched watched = watchedMovies.get(movie.getTconst());
                    if (watched != null) {
                        dto.setPersonalRating(watched.getPersonalRating());
                        dto.setRanking(watched.getRanking());
                    }

                    // Skip OMDB poster fetch for performance - lazy load on frontend if needed
                    // String posterUrl = omdbService.getPosterUrl(movie.getTconst());
                    // dto.setPosterUrl(posterUrl);

                    return dto;
                })
                .filter(dto -> minRating == null || (dto.getAverageRating() != null && dto.getAverageRating() >= minRating))
                .collect(Collectors.toList());
    }

    public List<ImdbMovieDTO> searchMovies(String query) {
        List<TitleBasic> movies = titleBasicRepository.findByPrimaryTitleStartsWithIgnoreCase(query);
        
        Set<String> tconsts = movies.stream()
                .map(TitleBasic::getTconst)
                .collect(Collectors.toSet());
        
        Map<String, TitleRating> ratings = titleRatingRepository.findByTconstIn(List.copyOf(tconsts))
                .stream()
                .collect(Collectors.toMap(TitleRating::getTconst, r -> r));
        
        Set<String> inWatchlist = watchlistRepository.findAll().stream()
                .map(w -> w.getImdbId())
                .collect(Collectors.toSet());
        
        Map<String, Watched> watchedMovies = watchedRepository.findAll().stream()
                .collect(Collectors.toMap(w -> w.getImdbId(), w -> w));
        
        return movies.stream()
                .map(movie -> {
                    ImdbMovieDTO dto = new ImdbMovieDTO();
                    dto.setTconst(movie.getTconst());
                    dto.setPrimaryTitle(movie.getPrimaryTitle());
                    dto.setOriginalTitle(movie.getOriginalTitle());
                    dto.setStartYear(movie.getStartYear());
                    dto.setRuntimeMinutes(movie.getRuntimeMinutes());
                    dto.setGenres(movie.getGenres());
                    
                    TitleRating rating = ratings.get(movie.getTconst());
                    if (rating != null) {
                        dto.setAverageRating(rating.getAverageRating());
                        dto.setNumVotes(rating.getNumVotes());
                    }

                    dto.setInWatchlist(inWatchlist.contains(movie.getTconst()));
                    dto.setWatched(watchedMovies.containsKey(movie.getTconst()));
                    Watched watched = watchedMovies.get(movie.getTconst());
                    if (watched != null) {
                        dto.setPersonalRating(watched.getPersonalRating());
                        dto.setRanking(watched.getRanking());
                    }

                    // Skip OMDB poster fetch for performance - lazy load on frontend if needed
                    // String posterUrl = omdbService.getPosterUrl(movie.getTconst());
                    // dto.setPosterUrl(posterUrl);

                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<ImdbMovieDTO> getTopRanked() {
        // Get all ranked movies ordered by ranking
        List<Watched> rankedMovies = watchedRepository.findByRankingIsNotNullOrderByRankingAsc();

        // Extract IMDB IDs
        List<String> movieIds = rankedMovies.stream()
                .map(Watched::getImdbId)
                .collect(Collectors.toList());

        // Fetch movie details from IMDB database
        List<TitleBasic> movies = titleBasicRepository.findByTconstIn(movieIds);

        // Create a map for easy lookup
        Map<String, TitleBasic> movieMap = movies.stream()
                .collect(Collectors.toMap(TitleBasic::getTconst, m -> m));

        // Get ratings
        Map<String, TitleRating> ratings = titleRatingRepository.findByTconstIn(movieIds)
                .stream()
                .collect(Collectors.toMap(TitleRating::getTconst, r -> r));

        Set<String> inWatchlist = watchlistRepository.findAll().stream()
                .map(w -> w.getImdbId())
                .collect(Collectors.toSet());

        // Convert to DTOs in ranking order
        return rankedMovies.stream()
                .map(watched -> {
                    TitleBasic movie = movieMap.get(watched.getImdbId());
                    if (movie == null) return null;

                    ImdbMovieDTO dto = new ImdbMovieDTO();
                    dto.setTconst(movie.getTconst());
                    dto.setPrimaryTitle(movie.getPrimaryTitle());
                    dto.setOriginalTitle(movie.getOriginalTitle());
                    dto.setStartYear(movie.getStartYear());
                    dto.setRuntimeMinutes(movie.getRuntimeMinutes());
                    dto.setGenres(movie.getGenres());

                    TitleRating rating = ratings.get(movie.getTconst());
                    if (rating != null) {
                        dto.setAverageRating(rating.getAverageRating());
                        dto.setNumVotes(rating.getNumVotes());
                    }

                    dto.setInWatchlist(inWatchlist.contains(movie.getTconst()));
                    dto.setWatched(true);
                    dto.setPersonalRating(watched.getPersonalRating());
                    dto.setRanking(watched.getRanking());

                    // Skip OMDB poster fetch for performance - lazy load on frontend if needed
                    // String posterUrl = omdbService.getPosterUrl(movie.getTconst());
                    // dto.setPosterUrl(posterUrl);

                    return dto;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    /**
     * Get a single movie by IMDB ID
     */
    public ImdbMovieDTO getMovieByImdbId(String imdbId) {
        TitleBasic movie = titleBasicRepository.findById(imdbId).orElse(null);
        if (movie == null) {
            return null;
        }

        ImdbMovieDTO dto = new ImdbMovieDTO();
        dto.setTconst(movie.getTconst());
        dto.setPrimaryTitle(movie.getPrimaryTitle());
        dto.setOriginalTitle(movie.getOriginalTitle());
        dto.setStartYear(movie.getStartYear());
        dto.setRuntimeMinutes(movie.getRuntimeMinutes());
        dto.setGenres(movie.getGenres());

        // Get rating
        titleRatingRepository.findById(imdbId).ifPresent(rating -> {
            dto.setAverageRating(rating.getAverageRating());
            dto.setNumVotes(rating.getNumVotes());
        });

        // Check watchlist and watched status
        dto.setInWatchlist(watchlistRepository.findByImdbId(imdbId).isPresent());
        watchedRepository.findByImdbId(imdbId).ifPresent(watched -> {
            dto.setWatched(true);
            dto.setPersonalRating(watched.getPersonalRating());
            dto.setRanking(watched.getRanking());
        });

        return dto;
    }

    /**
     * Get user's watchlist as ImdbMovieDTO list
     */
    public List<ImdbMovieDTO> getWatchlist() {
        List<String> movieIds = watchlistRepository.findAllByOrderByPriorityDesc()
                .stream()
                .map(w -> w.getImdbId())
                .collect(Collectors.toList());

        if (movieIds.isEmpty()) {
            return new ArrayList<>();
        }

        return movieIds.stream()
                .map(this::getMovieByImdbId)
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    /**
     * Get user's watched movies as ImdbMovieDTO list
     */
    public List<ImdbMovieDTO> getWatched() {
        List<String> movieIds = watchedRepository.findAll()
                .stream()
                .map(w -> w.getImdbId())
                .collect(Collectors.toList());

        if (movieIds.isEmpty()) {
            return new ArrayList<>();
        }

        return movieIds.stream()
                .map(this::getMovieByImdbId)
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
    }

    /**
     * Add movie to watchlist
     */
    public void addToWatchlist(String imdbId) {
        if (watchlistRepository.findByImdbId(imdbId).isEmpty()) {
            com.movies.api.model.primary.Watchlist watchlist = new com.movies.api.model.primary.Watchlist();
            watchlist.setImdbId(imdbId);
            watchlist.setPriority(5); // Default medium priority
            watchlistRepository.save(watchlist);
        }
    }

    /**
     * Remove movie from watchlist
     */
    public void removeFromWatchlist(String imdbId) {
        watchlistRepository.findByImdbId(imdbId).ifPresent(w -> {
            watchlistRepository.delete(w);
        });
    }

    /**
     * Mark movie as watched
     */
    public void markAsWatched(String imdbId, Double rating, Integer ranking) {
        Watched watched = watchedRepository.findByImdbId(imdbId)
                .orElse(new Watched());

        watched.setImdbId(imdbId);
        if (rating != null) {
            watched.setPersonalRating(rating);
        }
        if (ranking != null) {
            watched.setRanking(ranking);
        }

        watchedRepository.save(watched);
    }

    /**
     * Remove movie from watched list
     */
    public void removeFromWatched(String imdbId) {
        watchedRepository.findByImdbId(imdbId).ifPresent(w -> {
            watchedRepository.delete(w);
        });
    }
}
