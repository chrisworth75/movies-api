package com.movies.api.model.primary;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendation")
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "imdb_id", nullable = false)
    private String imdbId;

    @Column(name = "recommendation_score", nullable = false)
    private Double recommendationScore;

    @Column(name = "recommendation_reason", length = 1000)
    private String recommendationReason;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "is_dismissed")
    private Boolean isDismissed;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isDismissed == null) {
            isDismissed = false;
        }
    }

    // Constructors
    public Recommendation() {}

    public Recommendation(String imdbId, Double recommendationScore) {
        this.imdbId = imdbId;
        this.recommendationScore = recommendationScore;
        this.isDismissed = false;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImdbId() {
        return imdbId;
    }

    public void setImdbId(String imdbId) {
        this.imdbId = imdbId;
    }

    public Double getRecommendationScore() {
        return recommendationScore;
    }

    public void setRecommendationScore(Double recommendationScore) {
        this.recommendationScore = recommendationScore;
    }

    public String getRecommendationReason() {
        return recommendationReason;
    }

    public void setRecommendationReason(String recommendationReason) {
        this.recommendationReason = recommendationReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsDismissed() {
        return isDismissed;
    }

    public void setIsDismissed(Boolean isDismissed) {
        this.isDismissed = isDismissed;
    }
}
