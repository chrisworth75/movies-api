package com.movies.api.model.secondary;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "title_principals")
@IdClass(TitlePrincipal.TitlePrincipalId.class)
public class TitlePrincipal {

    @Id
    private String tconst;

    @Id
    private Integer ordering;

    private String nconst;

    private String category;

    private String job;

    private String characters;

    // Constructors
    public TitlePrincipal() {}

    // Getters and Setters
    public String getTconst() {
        return tconst;
    }

    public void setTconst(String tconst) {
        this.tconst = tconst;
    }

    public Integer getOrdering() {
        return ordering;
    }

    public void setOrdering(Integer ordering) {
        this.ordering = ordering;
    }

    public String getNconst() {
        return nconst;
    }

    public void setNconst(String nconst) {
        this.nconst = nconst;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public String getCharacters() {
        return characters;
    }

    public void setCharacters(String characters) {
        this.characters = characters;
    }

    // Composite Primary Key Class
    public static class TitlePrincipalId implements Serializable {
        private String tconst;
        private Integer ordering;

        public TitlePrincipalId() {}

        public TitlePrincipalId(String tconst, Integer ordering) {
            this.tconst = tconst;
            this.ordering = ordering;
        }

        // Getters and Setters
        public String getTconst() {
            return tconst;
        }

        public void setTconst(String tconst) {
            this.tconst = tconst;
        }

        public Integer getOrdering() {
            return ordering;
        }

        public void setOrdering(Integer ordering) {
            this.ordering = ordering;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            TitlePrincipalId that = (TitlePrincipalId) o;
            return tconst.equals(that.tconst) && ordering.equals(that.ordering);
        }

        @Override
        public int hashCode() {
            return tconst.hashCode() + ordering.hashCode();
        }
    }
}
