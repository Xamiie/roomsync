package com.roomsync.listing.domain;

import com.roomsync.shared.audit.BaseAuditEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "listings")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Listing extends BaseAuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "slug", nullable = false, unique = true, updatable = false)
    private String slug;

    @Column(name = "description", nullable = false, length = 2000)
    private String description;

    @Column(name = "price_per_month", nullable = false)
    private Long pricePerMonth;

    @Column(name = "security_deposit")
    private Long securityDeposit;

    @Column(name = "bills_included", nullable = false)
    @Builder.Default
    private boolean billsIncluded = false;

    @Column(name = "address", nullable = false)
    private String address;

    @Column(name = "nearest_landmark", length = 200)
    private String nearestLandmark;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "state", nullable = false)
    private String state;

    @Column(name = "country_name", nullable = false, updatable = false)
    private String countryName;

    @Column(name = "country_code", nullable = false, updatable = false)
    private String countryCode;

    @Column(name = "currency_code", nullable = false, updatable = false)
    private String currencyCode;

    @Column(name = "currency_symbol", nullable = false, updatable = false)
    private String currencySymbol;

    @Column(name = "location_lat")
    private Double locationLat;

    @Column(name = "location_lon")
    private Double locationLon;

    @Enumerated(EnumType.STRING)
    @Column(name = "listing_status", nullable = false)
    @Builder.Default
    private ListingStatus listingStatus = ListingStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false)
    private RoomType roomType;

    @Enumerated(EnumType.STRING)
    @Column(name = "bathroom_type", nullable = false)
    private BathroomType bathroomType;

    @Column(name = "furnished", nullable = false)
    @Builder.Default
    private boolean furnished = false;

    @Column(name = "parking_available", nullable = false)
    @Builder.Default
    private boolean parkingAvailable = false;

    @Column(name = "minimum_stay_months")
    private Integer minimumStayMonths;

    @Column(name = "max_occupants", nullable = false)
    @Builder.Default
    private Integer maxOccupants = 1;

    @Column(name = "available_from", nullable = false)
    private Instant availableFrom;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "view_count", nullable = false)
    @Builder.Default
    private int viewCount = 0;

    @Column(name = "boost_count", nullable = false)
    @Builder.Default
    private int boostCount = 0;

    @Column(name = "boosted_until")
    private Instant boostedUntil;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    @Builder.Default
    private List<ListingImage> images = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "listing_amenities", joinColumns = @JoinColumn(name = "listing_id"))
    @Column(name = "amenity", length = 60, nullable = false)
    @Builder.Default
    private Set<String> amenities = new HashSet<>();

    public void addImage(ListingImage image) {
        images.add(image);
        image.setListing(this);
    }
}
