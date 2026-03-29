package com.roomsync.listing.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ListingImageRepository extends JpaRepository<ListingImage, UUID> {
}
