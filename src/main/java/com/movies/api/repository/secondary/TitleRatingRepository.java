package com.movies.api.repository.secondary;

import com.movies.api.model.secondary.TitleRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TitleRatingRepository extends JpaRepository<TitleRating, String> {

    /**
     * Find highly rated titles
     */
    List<TitleRating> findByAverageRatingGreaterThanEqual(Double minRating);

    /**
     * Find titles with many votes
     */
    List<TitleRating> findByNumVotesGreaterThanEqual(Integer minVotes);

    /**
     * Find ratings by list of tconsts
     */
    List<TitleRating> findByTconstIn(List<String> tconsts);
}
