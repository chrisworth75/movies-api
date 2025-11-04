package com.movies.api.repository.primary;

import com.movies.api.model.primary.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {

    /**
     * Find a setting by its key
     */
    Optional<UserSettings> findBySettingKey(String settingKey);

    /**
     * Check if a setting exists
     */
    boolean existsBySettingKey(String settingKey);
}
