package com.roomsync.listing.application;

import com.roomsync.listing.domain.BathroomType;
import com.roomsync.listing.domain.ListingStatus;
import com.roomsync.listing.domain.RoomType;
import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Builder
public record ListingDto(
        UUID id,
        UUID userId,
        String title,
        String slug,
        String description,
        Long pricePerMonth,
        Long securityDeposit,
        boolean billsIncluded,
        String address,
        String nearestLandmark,
        String city,
        String state,
        String countryName,
        String countryCode,
        String currencyCode,
        String currencySymbol,
        Double locationLat,
        Double locationLon,
        ListingStatus listingStatus,
        RoomType roomType,
        BathroomType bathroomType,
        boolean furnished,
        boolean parkingAvailable,
        Integer minimumStayMonths,
        Integer maxOccupants,
        Instant availableFrom,
        Instant expiresAt,
        int viewCount,
        int boostCount,
        Instant boostedUntil,
        String rejectionReason,
        Instant createdAt,
        Instant updatedAt,
        List<ListingImageDto> images,
        Set<String> amenities
) {
}
