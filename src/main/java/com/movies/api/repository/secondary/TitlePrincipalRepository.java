package com.movies.api.repository.secondary;

import com.movies.api.model.secondary.TitlePrincipal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TitlePrincipalRepository extends JpaRepository<TitlePrincipal, TitlePrincipal.TitlePrincipalId> {

    /**
     * Find all cast/crew for a specific title
     */
    List<TitlePrincipal> findByTconst(String tconst);

    /**
     * Find all titles for a specific person
     */
    List<TitlePrincipal> findByNconst(String nconst);

    /**
     * Find by category (actor, director, etc.)
     */
    List<TitlePrincipal> findByTconstAndCategory(String tconst, String category);

    /**
     * Find titles where person has a specific role
     */
    @Query("SELECT tp FROM TitlePrincipal tp WHERE tp.nconst = :nconst AND tp.category = :category")
    List<TitlePrincipal> findByPersonAndCategory(@Param("nconst") String nconst, @Param("category") String category);
}
