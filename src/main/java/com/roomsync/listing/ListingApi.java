package com.roomsync.listing;

import java.time.Instant;

public interface ListingApi {
    ListingSearchDto getListingForSearch(String listingId);

    record ListingSearchDto(
            String slug, String title, String description, Long pricePerMonth,
            String city, String state, String countryCode, String roomType,
            String bathroomType, boolean furnished, Instant availableFrom,
            String status, Instant expiresAt, Instant deletedAt
    ) {}
}
