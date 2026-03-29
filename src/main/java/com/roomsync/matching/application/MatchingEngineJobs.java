package com.roomsync.matching.application;

import com.roomsync.matching.domain.PreferenceProfile;
import com.roomsync.matching.domain.PreferenceProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MatchingEngineJobs {

    private final MatchingService matchingService;
    private final PreferenceProfileRepository preferenceProfileRepository;

    @Scheduled(cron = "0 0 2 * * ?") // 2:00 AM nightly
    public void runNightlyFullRecompute() {
        log.info("Starting nightly full match recompute");
        List<PreferenceProfile> profiles = preferenceProfileRepository.findAllProfiles();
        for (PreferenceProfile profile : profiles) {
            matchingService.recomputeScoresForUser(profile.getUserId());
        }
        log.info("Finished nightly full match recompute");
    }
}
