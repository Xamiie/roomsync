package com.roomsync.user.application;

import jakarta.validation.constraints.NotBlank;

public record PhotoConfirmRequest(
        @NotBlank String secureUrl
) {
}
