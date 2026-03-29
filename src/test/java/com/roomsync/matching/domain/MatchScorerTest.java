package com.roomsync.matching.domain;

import com.roomsync.user.Gender;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MatchScorerTest {

    @Test
    void shouldScoreExactMatchCorrectly() {
        PreferenceProfile p1 = PreferenceProfile.builder()
                .budgetMin(1000L).budgetMax(2000L)
                .sleepSchedule(SleepSchedule.EARLY_BIRD)
                .cleanliness(Cleanliness.VERY_TIDY)
                .socialHabit(SocialLevel.VERY_SOCIAL)
                .smokingTolerance(SmokingTolerance.NO_SMOKING)
                .visitorTolerance(VisitorTolerance.PRIVATE)
                .petTolerance(PetTolerance.NO_PETS)
                .preferredGender(PreferredGender.PREFER_NOT_TO_SAY)
                .build();

        PreferenceProfile p2 = PreferenceProfile.builder()
                .budgetMin(1000L).budgetMax(2000L)
                .sleepSchedule(SleepSchedule.EARLY_BIRD)
                .cleanliness(Cleanliness.VERY_TIDY)
                .socialHabit(SocialLevel.VERY_SOCIAL)
                .smokingTolerance(SmokingTolerance.NO_SMOKING)
                .visitorTolerance(VisitorTolerance.PRIVATE)
                .petTolerance(PetTolerance.NO_PETS)
                .preferredGender(PreferredGender.PREFER_NOT_TO_SAY)
                .build();

        double score = MatchScorer.computeScore(p1, Gender.MALE, p2, Gender.MALE);
        assertEquals(1.0, score);
    }

    @Test
    void shouldScoreGenderMismatchAsZero() {
        PreferenceProfile p1 = PreferenceProfile.builder()
                .preferredGender(PreferredGender.FEMALE)
                .budgetMin(1000L).budgetMax(2000L)
                .build();

        PreferenceProfile p2 = PreferenceProfile.builder()
                .preferredGender(PreferredGender.PREFER_NOT_TO_SAY)
                .budgetMin(1000L).budgetMax(2000L)
                .build();

        // Seeker prefers female, but candidate is male
        double score = MatchScorer.computeScore(p1, Gender.MALE, p2, Gender.MALE);
        assertEquals(0.0, score);
    }
}
