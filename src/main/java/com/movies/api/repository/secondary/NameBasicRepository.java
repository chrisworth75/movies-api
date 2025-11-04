package com.movies.api.repository.secondary;

import com.movies.api.model.secondary.NameBasic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NameBasicRepository extends JpaRepository<NameBasic, String> {

    /**
     * Find people by profession
     */
    @Query("SELECT n FROM NameBasic n WHERE n.primaryProfession LIKE %:profession%")
    List<NameBasic> findByProfessionContaining(@Param("profession") String profession);

    /**
     * Find people by name
     */
    List<NameBasic> findByPrimaryNameContainingIgnoreCase(String name);

    /**
     * Find people by name starting with (case insensitive)
     */
    List<NameBasic> findByPrimaryNameStartsWithIgnoreCase(String name);
}
