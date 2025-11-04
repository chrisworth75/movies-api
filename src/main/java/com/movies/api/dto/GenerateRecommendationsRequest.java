package com.movies.api.dto;

public record GenerateRecommendationsRequest(
    Integer limit,
    Double actorWeight,
    Double directorWeight,
    Double genreWeight,
    Integer minYear,
    Integer maxYear
) {
    public GenerateRecommendationsRequest {
        // Set defaults if null
        if (limit == null || limit <= 0) {
            limit = 100;
        }
        if (actorWeight == null) {
            actorWeight = 10.0;
        }
        if (directorWeight == null) {
            directorWeight = 5.0;
        }
        if (genreWeight == null) {
            genreWeight = 2.0;
        }
        if (minYear == null) {
            minYear = 1950;
        }
        if (maxYear == null) {
            maxYear = 2025;
        }
    }
}
