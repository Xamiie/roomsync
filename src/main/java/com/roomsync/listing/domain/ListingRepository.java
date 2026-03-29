package com.roomsync.listing.domain;

import com.roomsync.shared.audit.SoftDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ListingRepository extends SoftDeleteRepository<Listing, UUID> {

    @Query("SELECT l FROM Listing l WHERE l.slug = :slug AND l.deletedAt IS NULL")
    Optional<Listing> findBySlug(@Param("slug") String slug);

    @Query("SELECT l FROM Listing l WHERE l.id = :id AND l.deletedAt IS NULL")
    Optional<Listing> findByIdAndNotDeleted(@Param("id") UUID id);

    @Query("SELECT l FROM Listing l WHERE l.userId = :userId AND l.deletedAt IS NULL")
    Page<Listing> findByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT l FROM Listing l WHERE l.listingStatus = :status AND l.deletedAt IS NULL AND (l.expiresAt IS NULL OR l.expiresAt > :now)")
    Page<Listing> findAllActive(
            @Param("status") ListingStatus status,
            @Param("now") Instant now,
            Pageable pageable);

    @Query("SELECT COUNT(l) FROM Listing l WHERE l.userId = :userId AND l.listingStatus IN ('ACTIVE', 'PENDING', 'DRAFT') AND l.deletedAt IS NULL")
    long countActiveListingsByUserId(@Param("userId") UUID userId);

    @Query("SELECT l FROM Listing l WHERE l.listingStatus = 'ACTIVE' AND l.expiresAt <= :now AND l.deletedAt IS NULL")
    List<Listing> findExpiredListings(@Param("now") Instant now);
}
