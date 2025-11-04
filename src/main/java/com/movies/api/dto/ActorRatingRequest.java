package com.movies.api.dto;

public record ActorRatingRequest(
    String imdbPersonId,
    Double rating,
    String notes
) {
}
