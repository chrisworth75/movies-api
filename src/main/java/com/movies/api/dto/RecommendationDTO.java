package com.movies.api.dto;

import java.util.List;

public record RecommendationDTO(
    String imdbId,
    String title,
    Integer year,
    String genres,
    Double recommendationScore,
    Double actorScore,
    Double directorScore,
    Double genreScore,
    Double imdbRatingScore,
    String recommendationReason,
    List<String> favoriteActorsInMovie,
    List<String> favoriteDirectorsInMovie,
    Double imdbRating,
    Integer numVotes
) {
}
