package com.roomsync.listing.application;

import com.roomsync.listing.ListingApi;
import com.roomsync.listing.domain.Listing;
import com.roomsync.listing.domain.ListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListingApiImpl implements ListingApi {

    private final ListingRepository listingRepository;

    @Override
    public ListingSearchDto getListingForSearch(String listingId) {
        Listing listing = listingRepository.findById(UUID.fromString(listingId)).orElse(null);
        if (listing == null) return null;

        return new ListingSearchDto(
                listing.getSlug(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getPricePerMonth(),
                listing.getCity(),
                listing.getState(),
                listing.getCountryCode(),
                listing.getRoomType() != null ? listing.getRoomType().name() : null,
                listing.getBathroomType() != null ? listing.getBathroomType().name() : null,
                listing.isFurnished(),
                listing.getAvailableFrom(),
                listing.getListingStatus() != null ? listing.getListingStatus().name() : null,
                listing.getExpiresAt(),
                listing.getDeletedAt()
        );
    }
}
