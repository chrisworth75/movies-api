package com.movies.api.repository.secondary;

import com.movies.api.model.secondary.TitleBasic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TitleBasicRepository extends JpaRepository<TitleBasic, String> {

    /**
     * Find movies by year range
     */
    List<TitleBasic> findByStartYearBetween(Integer minYear, Integer maxYear);

    /**
     * Find movies by genre (using LIKE)
     */
    @Query("SELECT t FROM TitleBasic t WHERE t.genres LIKE %:genre%")
    List<TitleBasic> findByGenreContaining(@Param("genre") String genre);

    /**
     * Find movies by type
     */
    List<TitleBasic> findByTitleType(String titleType);

    /**
     * Search movies by title (case insensitive)
     */
    List<TitleBasic> findByPrimaryTitleContainingIgnoreCase(String title);

    /**
     * Search movies by title starting with (case insensitive)
     */
    List<TitleBasic> findByPrimaryTitleStartsWithIgnoreCase(String title);

    /**
     * Find movies by list of tconsts
     */
    List<TitleBasic> findByTconstIn(List<String> tconsts);
}
