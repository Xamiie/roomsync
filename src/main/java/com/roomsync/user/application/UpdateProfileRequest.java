package com.roomsync.user.application;

import com.roomsync.user.Gender;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record UpdateProfileRequest(
        String firstName,
        String lastName,
        Instant dateOfBirth,
        String phoneNumber,
        String city,
        String state,
        @Size(max = 500) String bio,
        Gender gender,
        String occupation
) {
}
