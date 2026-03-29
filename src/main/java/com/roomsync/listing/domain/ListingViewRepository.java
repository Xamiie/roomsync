package com.roomsync.listing.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ListingViewRepository extends JpaRepository<ListingView, UUID> {
    Page<ListingView> findByListingIdOrderByViewedAtDesc(UUID listingId, Pageable pageable);

    // For basic plan (last 3 viewers)
    List<ListingView> findTop3ByListingIdOrderByViewedAtDesc(UUID listingId);

    boolean existsByListingIdAndViewerId(UUID listingId, UUID viewerId);
}
