package com.roomsync.listing.application;

import jakarta.validation.constraints.NotBlank;

public record PhotoConfirmRequest(
        @NotBlank String secureUrl
) {
}
