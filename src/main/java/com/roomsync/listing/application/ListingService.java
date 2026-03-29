package com.roomsync.listing.application;

import com.roomsync.listing.domain.Listing;
import com.roomsync.listing.domain.ListingImage;
import com.roomsync.listing.domain.ListingRepository;
import com.roomsync.listing.domain.ListingStatus;
import com.roomsync.listing.domain.ListingView;
import com.roomsync.listing.domain.ListingViewRepository;
import com.roomsync.shared.annotation.FeatureKey;
import com.roomsync.shared.annotation.RequiresFeature;
import com.roomsync.shared.exception.ListingException;
import com.roomsync.user.UserApi;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ListingService {

    private final ListingRepository listingRepository;
    private final ListingViewRepository listingViewRepository;
    private final ListingMapper listingMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final UserApi userApi;

    @Transactional
    public ListingDto createListing(String userId, CreateListingRequest request) {
        // Enforce EXTRA_LISTINGS via AOP later, but we can do a preliminary check if needed.
        // The prompt says @RequiresFeature(EXTRA_LISTINGS) enforces limits. We'll annotate this method later.

        UserApi.UserLocationDto user = userApi.getUserLocation(userId); // Use user service to get geo details

        String slug = generateSlug(request.title());

        Listing listing = Listing.builder()
                .userId(UUID.fromString(userId))
                .title(request.title())
                .slug(slug)
                .description(request.description())
                .pricePerMonth(request.pricePerMonth())
                .securityDeposit(request.securityDeposit())
                .billsIncluded(request.billsIncluded())
                .address(request.address())
                .nearestLandmark(request.nearestLandmark())
                .city(request.city())
                .state(request.state())
                .countryName(user.countryName())
                .countryCode(user.countryCode())
                .currencyCode(user.currencyCode())
                .currencySymbol(user.currencySymbol())
                .locationLat(request.locationLat())
                .locationLon(request.locationLon())
                .roomType(request.roomType())
                .bathroomType(request.bathroomType())
                .furnished(request.furnished())
                .parkingAvailable(request.parkingAvailable())
                .minimumStayMonths(request.minimumStayMonths())
                .maxOccupants(request.maxOccupants())
                .availableFrom(request.availableFrom())
                .listingStatus(ListingStatus.DRAFT)
                .build();

        if (request.amenities() != null) {
            if (request.amenities().size() > 20) {
                throw new ListingException("LST_004", "Maximum 20 amenities allowed", HttpStatus.BAD_REQUEST);
            }
            listing.getAmenities().addAll(request.amenities());
        }

        listing = listingRepository.save(listing);
        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingCreatedEvent(listing.getId()));

        return listingMapper.toDto(listing);
    }

    @Transactional
    public ListingDto updateListing(String userId, String listingId, UpdateListingRequest request) {
        Listing listing = getListingByIdAndOwner(listingId, userId);

        if (listing.getListingStatus() != ListingStatus.DRAFT && listing.getListingStatus() != ListingStatus.PENDING && listing.getRejectionReason() == null) {
            // It can be updated if it's DRAFT or REJECTED (which is DRAFT + rejectionReason)
            throw new ListingException("LST_002", "Only DRAFT or REJECTED listings can be updated", HttpStatus.BAD_REQUEST);
        }

        if (request.title() != null) listing.setTitle(request.title());
        if (request.description() != null) listing.setDescription(request.description());
        if (request.pricePerMonth() != null) listing.setPricePerMonth(request.pricePerMonth());
        if (request.securityDeposit() != null) listing.setSecurityDeposit(request.securityDeposit());
        if (request.billsIncluded() != null) listing.setBillsIncluded(request.billsIncluded());
        if (request.address() != null) listing.setAddress(request.address());
        if (request.nearestLandmark() != null) listing.setNearestLandmark(request.nearestLandmark());
        if (request.city() != null) listing.setCity(request.city());
        if (request.state() != null) listing.setState(request.state());
        if (request.locationLat() != null) listing.setLocationLat(request.locationLat());
        if (request.locationLon() != null) listing.setLocationLon(request.locationLon());
        if (request.roomType() != null) listing.setRoomType(request.roomType());
        if (request.bathroomType() != null) listing.setBathroomType(request.bathroomType());
        if (request.furnished() != null) listing.setFurnished(request.furnished());
        if (request.parkingAvailable() != null) listing.setParkingAvailable(request.parkingAvailable());
        if (request.minimumStayMonths() != null) listing.setMinimumStayMonths(request.minimumStayMonths());
        if (request.maxOccupants() != null) listing.setMaxOccupants(request.maxOccupants());
        if (request.availableFrom() != null) listing.setAvailableFrom(request.availableFrom());

        if (request.amenities() != null) {
            if (request.amenities().size() > 20) {
                throw new ListingException("LST_004", "Maximum 20 amenities allowed", HttpStatus.BAD_REQUEST);
            }
            listing.getAmenities().clear();
            listing.getAmenities().addAll(request.amenities());
        }

        listing = listingRepository.save(listing);
        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingUpdatedEvent(listing.getId()));

        return listingMapper.toDto(listing);
    }

    @Transactional
    public void deleteListing(String userId, String listingId) {
        Listing listing = getListingByIdAndOwner(listingId, userId);
        listing.setDeletedAt(Instant.now());
        listing.setListingStatus(ListingStatus.DELETED);
        listingRepository.save(listing);
        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingDeletedEvent(listing.getId()));
    }

    @Transactional
    public ListingDto submitListing(String userId, String listingId) {
        Listing listing = getListingByIdAndOwner(listingId, userId);

        if (listing.getListingStatus() != ListingStatus.DRAFT) {
            throw new ListingException("LST_002", "Only DRAFT listings can be submitted", HttpStatus.BAD_REQUEST);
        }

        ListingStatus oldStatus = listing.getListingStatus();
        listing.setListingStatus(ListingStatus.PENDING);
        listing.setRejectionReason(null);
        listing = listingRepository.save(listing);

        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingStatusChangedEvent(listing.getId(), oldStatus, ListingStatus.PENDING));
        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingUpdatedEvent(listing.getId()));

        return listingMapper.toDto(listing);
    }

    @Transactional
    public ListingDto getListing(String idOrSlug, String viewerId) {
        Listing listing;
        try {
            UUID id = UUID.fromString(idOrSlug);
            listing = listingRepository.findByIdAndNotDeleted(id)
                    .orElseThrow(() -> new ListingException("LST_001", "Listing not found", HttpStatus.NOT_FOUND));
        } catch (IllegalArgumentException e) {
            listing = listingRepository.findBySlug(idOrSlug)
                    .orElseThrow(() -> new ListingException("LST_001", "Listing not found", HttpStatus.NOT_FOUND));
        }

        if (viewerId != null && !listing.getUserId().toString().equals(viewerId)) {
            UUID viewerUUID = UUID.fromString(viewerId);
            if (!listingViewRepository.existsByListingIdAndViewerId(listing.getId(), viewerUUID)) {
                listing.setViewCount(listing.getViewCount() + 1);
                listingViewRepository.save(ListingView.builder()
                        .listing(listing)
                        .viewerId(viewerUUID)
                        .build());
                listingRepository.save(listing);
            }
        }

        return listingMapper.toDto(listing);
    }

    @Transactional(readOnly = true)
    public Page<ListingDto> getMyListings(String userId, Pageable pageable) {
        return listingRepository.findByUserId(UUID.fromString(userId), pageable)
                .map(listingMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ListingDto> searchListings(Pageable pageable) {
        // Simple search for now, will be replaced/complemented by Search module
        return listingRepository.findAllActive(ListingStatus.ACTIVE, Instant.now(), pageable)
                .map(listingMapper::toDto);
    }

    @Transactional
    @RequiresFeature(FeatureKey.BOOST)
    public ListingDto boostListing(String userId, String listingId) {
        Listing listing = getListingByIdAndOwner(listingId, userId);

        if (listing.getListingStatus() != ListingStatus.ACTIVE) {
            throw new ListingException("LST_003", "Only ACTIVE listings can be boosted", HttpStatus.BAD_REQUEST);
        }

        listing.setBoostCount(listing.getBoostCount() + 1);
        listing.setBoostedUntil(Instant.now().plus(Duration.ofDays(7))); // Assuming 7 days boost
        listing = listingRepository.save(listing);

        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingUpdatedEvent(listing.getId()));

        return listingMapper.toDto(listing);
    }

    @Transactional
    public ListingDto addImage(String userId, String listingId, com.roomsync.listing.application.PhotoConfirmRequest request, int displayOrder) {
        Listing listing = getListingByIdAndOwner(listingId, userId);

        if (listing.getImages().size() >= 10) {
            throw new ListingException("LST_005", "Maximum 10 images allowed", HttpStatus.BAD_REQUEST);
        }

        try {
            URI uri = new URI(request.secureUrl());
            if (!"res.cloudinary.com".equals(uri.getHost())) {
                throw new ListingException("LST_006", "Invalid image URL domain", HttpStatus.BAD_REQUEST);
            }
        } catch (URISyntaxException e) {
            throw new ListingException("LST_006", "Invalid image URL format", HttpStatus.BAD_REQUEST);
        }

        ListingImage image = ListingImage.builder()
                .imageUrl(request.secureUrl())
                .displayOrder(displayOrder)
                .build();

        listing.addImage(image);
        listing = listingRepository.save(listing);

        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingUpdatedEvent(listing.getId()));

        return listingMapper.toDto(listing);
    }

    // Admin Methods

    @Transactional
    public ListingDto approveListing(String adminId, String listingId) {
        Listing listing = listingRepository.findByIdAndNotDeleted(UUID.fromString(listingId))
                .orElseThrow(() -> new ListingException("LST_001", "Listing not found", HttpStatus.NOT_FOUND));

        if (listing.getListingStatus() != ListingStatus.PENDING) {
            throw new ListingException("LST_002", "Listing is not PENDING", HttpStatus.BAD_REQUEST);
        }

        ListingStatus oldStatus = listing.getListingStatus();
        listing.setListingStatus(ListingStatus.ACTIVE);
        listing.setExpiresAt(Instant.now().plus(Duration.ofDays(60)));
        listing = listingRepository.save(listing);

        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingStatusChangedEvent(listing.getId(), oldStatus, ListingStatus.ACTIVE));
        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingUpdatedEvent(listing.getId()));

        return listingMapper.toDto(listing);
    }

    @Transactional
    public ListingDto rejectListing(String adminId, String listingId, RejectListingRequest request) {
        Listing listing = listingRepository.findByIdAndNotDeleted(UUID.fromString(listingId))
                .orElseThrow(() -> new ListingException("LST_001", "Listing not found", HttpStatus.NOT_FOUND));

        if (listing.getListingStatus() != ListingStatus.PENDING) {
            throw new ListingException("LST_002", "Listing is not PENDING", HttpStatus.BAD_REQUEST);
        }

        ListingStatus oldStatus = listing.getListingStatus();
        listing.setListingStatus(ListingStatus.DRAFT);
        listing.setRejectionReason(request.rejectionReason());
        listing = listingRepository.save(listing);

        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingStatusChangedEvent(listing.getId(), oldStatus, ListingStatus.DRAFT));
        eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingUpdatedEvent(listing.getId()));

        return listingMapper.toDto(listing);
    }

    @Scheduled(cron = "0 0 * * * *") // Run every hour
    @Transactional
    public void expireOldListings() {
        List<Listing> expiredListings = listingRepository.findExpiredListings(Instant.now());
        for (Listing listing : expiredListings) {
            ListingStatus oldStatus = listing.getListingStatus();
            listing.setListingStatus(ListingStatus.EXPIRED);
            listingRepository.save(listing);
            eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingStatusChangedEvent(listing.getId(), oldStatus, ListingStatus.EXPIRED));
            eventPublisher.publishEvent(new com.roomsync.listing.ListingEvents.ListingUpdatedEvent(listing.getId()));
        }
    }

    private Listing getListingByIdAndOwner(String listingId, String userId) {
        Listing listing = listingRepository.findByIdAndNotDeleted(UUID.fromString(listingId))
                .orElseThrow(() -> new ListingException("LST_001", "Listing not found", HttpStatus.NOT_FOUND));

        if (!listing.getUserId().toString().equals(userId)) {
            throw new ListingException("LST_007", "Not authorized to access this listing", HttpStatus.FORBIDDEN);
        }

        return listing;
    }

    private String generateSlug(String title) {
        String base = slugify(title);
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        return base + "-" + suffix;
    }

    private static final Pattern NONLATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");

    private String slugify(String input) {
        String nowhitespace = WHITESPACE.matcher(input).replaceAll("-");
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        String slug = NONLATIN.matcher(normalized).replaceAll("");
        return slug.toLowerCase(Locale.ENGLISH);
    }
}
