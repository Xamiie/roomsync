package com.roomsync.subscription.application;

import lombok.Builder;

@Builder
public record PaymentInitializationResponse(
        String authorizationUrl,
        String reference
) {
}
