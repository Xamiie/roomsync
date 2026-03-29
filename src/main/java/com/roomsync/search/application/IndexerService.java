package com.roomsync.search.application;

import com.roomsync.listing.ListingApi;
import com.roomsync.search.domain.ListingDocument;
import com.roomsync.search.domain.ListingSearchRepository;
import com.roomsync.search.domain.UserDocument;
import com.roomsync.search.domain.UserSearchRepository;
import com.roomsync.user.UserApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class IndexerService {

    private final UserApi userApi;
    private final ListingApi listingApi;
    private final UserSearchRepository userSearchRepository;
    private final ListingSearchRepository listingSearchRepository;

    @Transactional(readOnly = true)
    public void indexUser(UUID userId) {
        UserApi.UserSearchDto user = userApi.getUserForSearch(userId.toString());
        if (user != null) {
            UserDocument doc = UserDocument.builder()
                    .id(userId)
                    .firstName(user.firstName())
                    .lastName(user.lastName())
                    .bio(user.bio())
                    .city(user.city())
                    .state(user.state())
                    .countryCode(user.countryCode())
                    .build();
            userSearchRepository.save(doc);
            log.debug("Indexed user {}", userId);
        } else {
            userSearchRepository.deleteById(userId);
            log.debug("Removed user {} from index", userId);
        }
    }

    @Transactional(readOnly = true)
    public void indexListing(UUID listingId) {
        ListingApi.ListingSearchDto listing = listingApi.getListingForSearch(listingId.toString());
        if (listing != null && listing.deletedAt() == null) {
            ListingDocument doc = ListingDocument.builder()
                    .id(listingId)
                    .slug(listing.slug())
                    .title(listing.title())
                    .description(listing.description())
                    .pricePerMonth(listing.pricePerMonth())
                    .city(listing.city())
                    .state(listing.state())
                    .countryCode(listing.countryCode())
                    .roomType(listing.roomType())
                    .bathroomType(listing.bathroomType())
                    .furnished(listing.furnished())
                    .availableFrom(listing.availableFrom())
                    .status(listing.status())
                    .expiresAt(listing.expiresAt())
                    .deletedAt(listing.deletedAt())
                    .build();
            listingSearchRepository.save(doc);
            log.debug("Indexed listing {}", listingId);
        } else {
            listingSearchRepository.deleteById(listingId);
            log.debug("Removed listing {} from index", listingId);
        }
    }

    public void removeListing(UUID listingId) {
        listingSearchRepository.deleteById(listingId);
    }
}
