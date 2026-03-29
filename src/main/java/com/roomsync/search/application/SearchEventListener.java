package com.roomsync.search.application;

import com.roomsync.listing.ListingEvents;
import com.roomsync.user.UserCreatedEvent;
import com.roomsync.user.UserProfileUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SearchEventListener {

    private final IndexerService indexerService;

    @Async
    @EventListener
    public void onUserCreated(UserCreatedEvent event) {
        indexerService.indexUser(event.userId());
    }

    @Async
    @EventListener
    public void onUserProfileUpdated(UserProfileUpdatedEvent event) {
        indexerService.indexUser(event.userId());
    }

    @Async
    @EventListener
    public void onListingCreated(ListingEvents.ListingCreatedEvent event) {
        indexerService.indexListing(event.listingId());
    }

    @Async
    @EventListener
    public void onListingUpdated(ListingEvents.ListingUpdatedEvent event) {
        indexerService.indexListing(event.listingId());
    }

    @Async
    @EventListener
    public void onListingStatusChanged(ListingEvents.ListingStatusChangedEvent event) {
        indexerService.indexListing(event.listingId());
    }

    @Async
    @EventListener
    public void onListingDeleted(ListingEvents.ListingDeletedEvent event) {
        indexerService.removeListing(event.listingId());
    }
}
