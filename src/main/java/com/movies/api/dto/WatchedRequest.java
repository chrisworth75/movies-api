package com.movies.api.dto;

import java.time.LocalDate;

public record WatchedRequest(
    String imdbId,
    LocalDate watchDate,
    Double personalRating,
    Integer ranking,
    String notes,
    Boolean rewatch
) {}
