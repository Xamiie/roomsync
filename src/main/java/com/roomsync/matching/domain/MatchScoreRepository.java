package com.roomsync.matching.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MatchScoreRepository extends JpaRepository<MatchScore, UUID> {
    Optional<MatchScore> findBySeekerIdAndCandidateId(UUID seekerId, UUID candidateId);
    void deleteBySeekerId(UUID seekerId);
    void deleteByCandidateId(UUID candidateId);
}
