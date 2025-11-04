package com.movies.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class TmdbService {

    private static final String TMDB_API_KEY = "YOUR_TMDB_API_KEY"; // Free API key from themoviedb.org
    private static final String TMDB_FIND_URL = "https://api.themoviedb.org/3/find/{imdb_id}?api_key={api_key}&external_source=imdb_id";
    private static final String TMDB_IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w500";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public TmdbService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Cacheable(value = "tmdbPosters", key = "#imdbId")
    public Map<String, String> getMovieImages(String imdbId) {
        Map<String, String> images = new HashMap<>();
        images.put("posterUrl", null);
        images.put("backdropUrl", null);

        // Skip API call if no API key configured
        if (TMDB_API_KEY.equals("YOUR_TMDB_API_KEY")) {
            return images;
        }

        try {
            Map<String, String> params = new HashMap<>();
            params.put("imdb_id", imdbId);
            params.put("api_key", TMDB_API_KEY);

            String response = restTemplate.getForObject(TMDB_FIND_URL, String.class, params);
            JsonNode root = objectMapper.readTree(response);

            JsonNode movieResults = root.get("movie_results");
            if (movieResults != null && movieResults.isArray() && movieResults.size() > 0) {
                JsonNode movie = movieResults.get(0);

                String posterPath = movie.has("poster_path") && !movie.get("poster_path").isNull()
                        ? movie.get("poster_path").asText()
                        : null;

                String backdropPath = movie.has("backdrop_path") && !movie.get("backdrop_path").isNull()
                        ? movie.get("backdrop_path").asText()
                        : null;

                if (posterPath != null) {
                    images.put("posterUrl", TMDB_IMAGE_BASE_URL + posterPath);
                }

                if (backdropPath != null) {
                    images.put("backdropUrl", TMDB_IMAGE_BASE_URL + backdropPath);
                }
            }
        } catch (Exception e) {
            // Silently fail - just return null images
        }

        return images;
    }
}
