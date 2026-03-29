package com.roomsync.matching.application;

import com.roomsync.matching.domain.Cleanliness;
import com.roomsync.matching.domain.PetTolerance;
import com.roomsync.matching.domain.PreferenceProfile;
import com.roomsync.matching.domain.PreferenceProfileRepository;
import com.roomsync.matching.domain.PreferredGender;
import com.roomsync.matching.domain.SleepSchedule;
import com.roomsync.matching.domain.SmokingTolerance;
import com.roomsync.matching.domain.SocialLevel;
import com.roomsync.matching.domain.VisitorTolerance;
import com.roomsync.shared.exception.ValidationException;
import com.roomsync.user.UserProfileUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PreferenceService {

    private final PreferenceProfileRepository preferenceProfileRepository;
    private final PreferenceMapper preferenceMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public PreferenceDto getMyPreferences(String userId) {
        return preferenceProfileRepository.findByUserId(UUID.fromString(userId))
                .map(preferenceMapper::toDto)
                .orElse(null); // The controller or front-end can handle null
    }

    @Transactional
    public PreferenceDto updateMyPreferences(String userId, UpdatePreferenceRequest request) {
        if (request.maxPreferredAge() != null && request.minPreferredAge() != null) {
            if (request.maxPreferredAge() < request.minPreferredAge()) {
                throw new ValidationException("VAL_002", "Max preferred age must be greater than or equal to min preferred age", HttpStatus.BAD_REQUEST);
            }
        }

        PreferenceProfile profile = preferenceProfileRepository.findByUserId(UUID.fromString(userId))
                .orElse(PreferenceProfile.builder().userId(UUID.fromString(userId)).build());

        profile.setBudgetMin(request.budgetMin());
        profile.setBudgetMax(request.budgetMax());
        profile.setPreferredGender(request.preferredGender() != null ? request.preferredGender() : PreferredGender.PREFER_NOT_TO_SAY);
        profile.setCleanliness(request.cleanliness());
        profile.setSleepSchedule(request.sleepSchedule());
        profile.setSocialHabit(request.socialHabit());
        profile.setPetTolerance(request.petTolerance());
        profile.setSmokingTolerance(request.smokingTolerance());
        profile.setVisitorTolerance(request.visitorTolerance());
        profile.setMinPreferredAge(request.minPreferredAge());
        profile.setMaxPreferredAge(request.maxPreferredAge());
        profile.setPreferredState(request.preferredState());
        profile.setPreferredCity(request.preferredCity());

        profile = preferenceProfileRepository.save(profile);

        eventPublisher.publishEvent(new UserProfileUpdatedEvent(UUID.fromString(userId)));

        return preferenceMapper.toDto(profile);
    }
}
