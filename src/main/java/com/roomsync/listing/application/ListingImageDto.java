package com.roomsync.listing.application;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ListingImageDto(
        UUID id,
        String imageUrl,
        int displayOrder,
        Instant uploadedAt
) {
}
