package com.movies.api.model.primary;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "director_ratings")
public class DirectorRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "imdb_person_id", unique = true, nullable = false)
    private String imdbPersonId;

    @Column(nullable = false)
    private Double rating;

    private String notes;

    @Column(name = "added_date")
    private LocalDateTime addedDate;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @PrePersist
    protected void onCreate() {
        addedDate = LocalDateTime.now();
        updatedDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedDate = LocalDateTime.now();
    }

    // Constructors
    public DirectorRating() {}

    public DirectorRating(String imdbPersonId, Double rating, String notes) {
        this.imdbPersonId = imdbPersonId;
        this.rating = rating;
        this.notes = notes;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImdbPersonId() {
        return imdbPersonId;
    }

    public void setImdbPersonId(String imdbPersonId) {
        this.imdbPersonId = imdbPersonId;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
}
