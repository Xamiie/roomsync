package com.roomsync.matching.application;

import com.roomsync.matching.domain.Cleanliness;
import com.roomsync.matching.domain.PetTolerance;
import com.roomsync.matching.domain.PreferredGender;
import com.roomsync.matching.domain.SleepSchedule;
import com.roomsync.matching.domain.SmokingTolerance;
import com.roomsync.matching.domain.SocialLevel;
import com.roomsync.matching.domain.VisitorTolerance;
import lombok.Builder;

import java.util.UUID;

@Builder
public record PreferenceDto(
        UUID id,
        UUID userId,
        Long budgetMin,
        Long budgetMax,
        PreferredGender preferredGender,
        Cleanliness cleanliness,
        SleepSchedule sleepSchedule,
        SocialLevel socialHabit,
        PetTolerance petTolerance,
        SmokingTolerance smokingTolerance,
        VisitorTolerance visitorTolerance,
        Integer minPreferredAge,
        Integer maxPreferredAge,
        String preferredState,
        String preferredCity
) {
}
