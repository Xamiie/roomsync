package com.roomsync.listing.application;

import com.roomsync.listing.domain.BathroomType;
import com.roomsync.listing.domain.Listing;
import com.roomsync.listing.domain.ListingRepository;
import com.roomsync.listing.domain.ListingStatus;
import com.roomsync.listing.domain.ListingViewRepository;
import com.roomsync.listing.domain.RoomType;
import com.roomsync.shared.exception.ListingException;

import com.roomsync.user.UserApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;
    @Mock
    private ListingViewRepository listingViewRepository;
    @Mock
    private ListingMapper listingMapper;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private UserApi userApi;

    @InjectMocks
    private ListingService listingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createListingShouldSaveAndPublishEvent() {
        String userId = UUID.randomUUID().toString();
        CreateListingRequest request = new CreateListingRequest(
                "Nice Room", "Desc", 50000L, 10000L, false, "123 St", "Landmark",
                "Lagos", "Lagos", 0.0, 0.0, RoomType.SINGLE, BathroomType.PRIVATE,
                true, false, 6, 1, Instant.now(), null);

        UserApi.UserLocationDto user = new UserApi.UserLocationDto("Nigeria", "NG", "NGN", "N");
        when(userApi.getUserLocation(userId)).thenReturn(user);

        Listing savedListing = Listing.builder().id(UUID.randomUUID()).build();
        when(listingRepository.save(any(Listing.class))).thenReturn(savedListing);
        when(listingMapper.toDto(any(Listing.class))).thenReturn(ListingDto.builder().build());

        listingService.createListing(userId, request);

        verify(listingRepository).save(any(Listing.class));
        verify(eventPublisher).publishEvent(any(com.roomsync.listing.ListingEvents.ListingCreatedEvent.class));
    }

    @Test
    void submitListingShouldThrowIfNotDraft() {
        String userId = UUID.randomUUID().toString();
        String listingId = UUID.randomUUID().toString();

        Listing listing = Listing.builder()
                .id(UUID.fromString(listingId))
                .userId(UUID.fromString(userId))
                .listingStatus(ListingStatus.ACTIVE)
                .build();

        when(listingRepository.findByIdAndNotDeleted(UUID.fromString(listingId))).thenReturn(Optional.of(listing));

        assertThrows(ListingException.class, () -> listingService.submitListing(userId, listingId));
    }
}
