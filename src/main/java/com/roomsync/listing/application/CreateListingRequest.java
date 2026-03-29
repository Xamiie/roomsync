package com.roomsync.listing.application;

import com.roomsync.listing.domain.BathroomType;
import com.roomsync.listing.domain.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Set;

public record CreateListingRequest(
        @NotBlank @Size(max = 120) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @Min(0) Long pricePerMonth,
        @Min(0) Long securityDeposit,
        boolean billsIncluded,
        @NotBlank String address,
        @Size(max = 200) String nearestLandmark,
        @NotBlank String city,
        @NotBlank String state,
        Double locationLat,
        Double locationLon,
        @NotNull RoomType roomType,
        @NotNull BathroomType bathroomType,
        boolean furnished,
        boolean parkingAvailable,
        @Min(1) Integer minimumStayMonths,
        @NotNull @Min(1) Integer maxOccupants,
        @NotNull Instant availableFrom,
        @Size(max = 20) Set<@NotBlank @Size(max = 60) String> amenities
) {
}
