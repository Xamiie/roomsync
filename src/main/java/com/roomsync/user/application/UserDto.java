package com.roomsync.user.application;

import com.roomsync.user.Gender;
import com.roomsync.user.domain.UserRole;
import com.roomsync.user.domain.UserStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record UserDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        Instant dateOfBirth,
        UserRole userRole,
        String phoneNumber,
        String city,
        String state,
        String countryName,
        String countryCode,
        String currencyCode,
        String currencySymbol,
        UserStatus userStatus,
        String bio,
        String profileImageUrl,
        Gender gender,
        boolean isVerified,
        String occupation,
        Instant createdAt,
        Instant updatedAt
) {
}
