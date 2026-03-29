package com.roomsync.listing.application;

import com.roomsync.listing.domain.BathroomType;
import com.roomsync.listing.domain.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Set;

public record UpdateListingRequest(
        @Size(max = 120) String title,
        @Size(max = 2000) String description,
        @Min(0) Long pricePerMonth,
        @Min(0) Long securityDeposit,
        Boolean billsIncluded,
        String address,
        @Size(max = 200) String nearestLandmark,
        String city,
        String state,
        Double locationLat,
        Double locationLon,
        RoomType roomType,
        BathroomType bathroomType,
        Boolean furnished,
        Boolean parkingAvailable,
        @Min(1) Integer minimumStayMonths,
        @Min(1) Integer maxOccupants,
        Instant availableFrom,
        @Size(max = 20) Set<@Size(max = 60) String> amenities
) {
}
