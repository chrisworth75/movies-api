package com.movies.api.dto;

public record WatchlistRequest(
    String imdbId,
    Integer priority,
    String notes
) {
}
