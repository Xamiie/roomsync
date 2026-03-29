package com.roomsync.matching.application;

import com.roomsync.matching.domain.Cleanliness;
import com.roomsync.matching.domain.PetTolerance;
import com.roomsync.matching.domain.PreferredGender;
import com.roomsync.matching.domain.SleepSchedule;
import com.roomsync.matching.domain.SmokingTolerance;
import com.roomsync.matching.domain.SocialLevel;
import com.roomsync.matching.domain.VisitorTolerance;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdatePreferenceRequest(
        @NotNull @Min(0) Long budgetMin,
        @NotNull @Min(0) Long budgetMax,
        PreferredGender preferredGender,
        @NotNull Cleanliness cleanliness,
        @NotNull SleepSchedule sleepSchedule,
        @NotNull SocialLevel socialHabit,
        @NotNull PetTolerance petTolerance,
        @NotNull SmokingTolerance smokingTolerance,
        @NotNull VisitorTolerance visitorTolerance,
        @Min(18) Integer minPreferredAge,
        Integer maxPreferredAge,
        @Size(max = 100) String preferredState,
        @Size(max = 100) String preferredCity
) {
}
