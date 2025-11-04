package com.movies.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.movies.api.model.primary.MovieMetadata;
import com.movies.api.repository.primary.MovieMetadataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class OmdbService {

    @Value("${omdb.api.key}")
    private String apiKey;

    @Autowired
    private MovieMetadataRepository movieMetadataRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Get poster URL for a movie by IMDB ID (with caching)
     * @param imdbId IMDB ID (e.g., "tt0137523")
     * @return Poster URL or null if not found
     */
    public String getPosterUrl(String imdbId) {
        // Check cache first
        Optional<MovieMetadata> cached = movieMetadataRepository.findByImdbId(imdbId);
        if (cached.isPresent()) {
            return cached.get().getPosterUrl();
        }

        // Fetch from OMDB and cache
        MovieMetadata metadata = fetchAndCacheMetadata(imdbId);
        return metadata != null ? metadata.getPosterUrl() : null;
    }

    /**
     * Fetch full movie metadata from OMDB and cache it
     * @param imdbId IMDB ID
     * @return MovieMetadata or null if not found
     */
    private MovieMetadata fetchAndCacheMetadata(String imdbId) {
        try {
            String url = String.format("http://www.omdbapi.com/?i=%s&apikey=%s", imdbId, apiKey);
            String response = restTemplate.getForObject(url, String.class);

            if (response != null) {
                JsonNode root = objectMapper.readTree(response);

                // Check if the response was successful
                if (!"True".equals(root.path("Response").asText())) {
                    return null;
                }

                MovieMetadata metadata = new MovieMetadata(imdbId);

                // Extract and set all fields
                String poster = root.path("Poster").asText();
                metadata.setPosterUrl(poster != null && !poster.equals("N/A") ? poster : null);

                String plot = root.path("Plot").asText();
                metadata.setPlot(plot != null && !plot.equals("N/A") ? plot : null);

                String runtime = root.path("Runtime").asText();
                metadata.setRuntime(runtime != null && !runtime.equals("N/A") ? runtime : null);

                String rated = root.path("Rated").asText();
                metadata.setRated(rated != null && !rated.equals("N/A") ? rated : null);

                String released = root.path("Released").asText();
                metadata.setReleased(released != null && !released.equals("N/A") ? released : null);

                String director = root.path("Director").asText();
                metadata.setDirector(director != null && !director.equals("N/A") ? director : null);

                String actors = root.path("Actors").asText();
                metadata.setActors(actors != null && !actors.equals("N/A") ? actors : null);

                String country = root.path("Country").asText();
                metadata.setCountry(country != null && !country.equals("N/A") ? country : null);

                String awards = root.path("Awards").asText();
                metadata.setAwards(awards != null && !awards.equals("N/A") ? awards : null);

                // Save to cache
                return movieMetadataRepository.save(metadata);
            }
        } catch (Exception e) {
            // Log error but don't fail - just return null
            System.err.println("Error fetching metadata for " + imdbId + ": " + e.getMessage());
        }
        return null;
    }

    /**
     * Get cached metadata for a movie (doesn't fetch if not cached)
     * @param imdbId IMDB ID
     * @return MovieMetadata or null if not cached
     */
    public MovieMetadata getCachedMetadata(String imdbId) {
        return movieMetadataRepository.findByImdbId(imdbId).orElse(null);
    }
}
