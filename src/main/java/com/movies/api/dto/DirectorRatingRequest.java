package com.movies.api.dto;

public record DirectorRatingRequest(
    String imdbPersonId,
    Double rating,
    String notes
) {
}
