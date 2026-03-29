package com.roomsync.matching.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PreferenceProfileRepository extends JpaRepository<PreferenceProfile, UUID> {
    Optional<PreferenceProfile> findByUserId(UUID userId);

    @Query("SELECT p FROM PreferenceProfile p")
    List<PreferenceProfile> findAllProfiles();
}
