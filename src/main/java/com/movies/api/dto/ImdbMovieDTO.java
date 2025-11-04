package com.movies.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImdbMovieDTO {
    private String tconst;           // IMDB ID (e.g., tt0111161)
    private String primaryTitle;
    private String originalTitle;
    private Integer startYear;
    private Integer runtimeMinutes;
    private String genres;
    private Double averageRating;
    private Integer numVotes;

    // User interaction status
    private boolean inWatchlist;
    private boolean watched;
    private Double personalRating;   // User's personal rating if watched
    private Integer ranking;         // User's ranking for top 100 list (1-100+)

    // TMDB data
    private String posterUrl;        // Movie poster image URL
    private String backdropUrl;      // Backdrop/banner image URL

    // Recommendation data (populated when returned from recommendations endpoint)
    private Double recommendationScore;
    private String recommendationReason;
}
