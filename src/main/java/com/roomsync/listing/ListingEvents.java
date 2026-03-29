package com.roomsync.listing;

import com.roomsync.listing.domain.ListingStatus;

import java.util.UUID;

public class ListingEvents {
    public record ListingCreatedEvent(UUID listingId) {}
    public record ListingUpdatedEvent(UUID listingId) {}
    public record ListingDeletedEvent(UUID listingId) {}
    public record ListingStatusChangedEvent(UUID listingId, ListingStatus oldStatus, ListingStatus newStatus) {}
}
