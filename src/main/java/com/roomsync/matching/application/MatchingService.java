package com.roomsync.matching.application;

import com.roomsync.matching.domain.MatchScore;
import com.roomsync.matching.domain.MatchScoreRepository;
import com.roomsync.matching.domain.MatchScorer;
import com.roomsync.matching.domain.PreferenceProfile;
import com.roomsync.matching.domain.PreferenceProfileRepository;
import com.roomsync.shared.exception.SystemException;
import com.roomsync.user.UserApi;
import com.roomsync.user.Gender;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final PreferenceProfileRepository preferenceProfileRepository;
    private final MatchScoreRepository matchScoreRepository;
    private final UserApi userApi;
    private final RedisTemplate<String, String> redisTemplate;

    @Transactional
    public void recomputeScoresForUser(UUID userId) {
        PreferenceProfile seeker = preferenceProfileRepository.findByUserId(userId).orElse(null);
        if (seeker == null) return;

        Gender seekerGender = userApi.getUserGender(userId.toString());
        if (seekerGender == null) return;

        List<PreferenceProfile> allProfiles = preferenceProfileRepository.findAllProfiles();

        for (PreferenceProfile candidate : allProfiles) {
            if (candidate.getUserId().equals(userId)) continue;

            Gender candidateGender = userApi.getUserGender(candidate.getUserId().toString());
            if (candidateGender == null) continue;

            double score = MatchScorer.computeScore(seeker, seekerGender, candidate, candidateGender);

            MatchScore matchScore = matchScoreRepository.findBySeekerIdAndCandidateId(userId, candidate.getUserId())
                    .orElse(MatchScore.builder()
                            .seekerId(userId)
                            .candidateId(candidate.getUserId())
                            .build());

            matchScore.setScore(score);
            matchScoreRepository.save(matchScore);

            // Also save candidate -> seeker
            MatchScore reverseMatch = matchScoreRepository.findBySeekerIdAndCandidateId(candidate.getUserId(), userId)
                    .orElse(MatchScore.builder()
                            .seekerId(candidate.getUserId())
                            .candidateId(userId)
                            .build());
            reverseMatch.setScore(score); // since it's symmetric in this basic impl
            matchScoreRepository.save(reverseMatch);

            // Cache pairwise score
            redisTemplate.opsForValue().set("match:" + userId + ":" + candidate.getUserId(), String.valueOf(score), 24, TimeUnit.HOURS);
            redisTemplate.opsForValue().set("match:" + candidate.getUserId() + ":" + userId, String.valueOf(score), 24, TimeUnit.HOURS);
        }

        // Invalidate full match lists
        redisTemplate.delete("matches:" + userId);
    }
}
