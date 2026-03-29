package com.roomsync.listing.application;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ListingViewDto(
        UUID id,
        UUID viewerId,
        Instant viewedAt
) {
}
