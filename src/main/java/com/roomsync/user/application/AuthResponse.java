package com.roomsync.user.application;

import lombok.Builder;

@Builder
public record AuthResponse(
        String accessToken,
        String refreshToken,
        UserDto user
) {
}
