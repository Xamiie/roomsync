package com.roomsync.listing.presentation;

import com.roomsync.listing.application.CreateListingRequest;
import com.roomsync.listing.application.ListingDto;
import com.roomsync.listing.application.ListingService;
import com.roomsync.listing.application.RejectListingRequest;
import com.roomsync.listing.application.UpdateListingRequest;
import com.roomsync.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    @PostMapping("/listings")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ListingDto> createListing(@AuthenticationPrincipal UserDetails userDetails,
                                                 @Valid @RequestBody CreateListingRequest request) {
        ListingDto listing = listingService.createListing(userDetails.getUsername(), request);
        return ApiResponse.success(listing, "Listing created as DRAFT");
    }

    @GetMapping("/listings/{idOrSlug}")
    public ApiResponse<ListingDto> getListing(@PathVariable String idOrSlug,
                                              @AuthenticationPrincipal UserDetails userDetails) {
        String viewerId = userDetails != null ? userDetails.getUsername() : null;
        ListingDto listing = listingService.getListing(idOrSlug, viewerId);
        return ApiResponse.success(listing, "Listing retrieved");
    }

    @PutMapping("/listings/{id}")
    public ApiResponse<ListingDto> updateListing(@AuthenticationPrincipal UserDetails userDetails,
                                                 @PathVariable String id,
                                                 @Valid @RequestBody UpdateListingRequest request) {
        ListingDto listing = listingService.updateListing(userDetails.getUsername(), id, request);
        return ApiResponse.success(listing, "Listing updated");
    }

    @DeleteMapping("/listings/{id}")
    public ApiResponse<Void> deleteListing(@AuthenticationPrincipal UserDetails userDetails,
                                           @PathVariable String id) {
        listingService.deleteListing(userDetails.getUsername(), id);
        return ApiResponse.success(null, "Listing deleted");
    }

    @PostMapping("/listings/{id}/submit")
    public ApiResponse<ListingDto> submitListing(@AuthenticationPrincipal UserDetails userDetails,
                                                 @PathVariable String id) {
        ListingDto listing = listingService.submitListing(userDetails.getUsername(), id);
        return ApiResponse.success(listing, "Listing submitted for review");
    }

    @PostMapping("/listings/{id}/boost")
    public ApiResponse<ListingDto> boostListing(@AuthenticationPrincipal UserDetails userDetails,
                                                @PathVariable String id) {
        ListingDto listing = listingService.boostListing(userDetails.getUsername(), id);
        return ApiResponse.success(listing, "Listing boosted successfully");
    }

    @GetMapping("/listings")
    public ApiResponse<Page<ListingDto>> searchListings(Pageable pageable) {
        Page<ListingDto> listings = listingService.searchListings(pageable);
        return ApiResponse.success(listings, "Listings retrieved");
    }

    @GetMapping("/listings/my")
    public ApiResponse<Page<ListingDto>> getMyListings(@AuthenticationPrincipal UserDetails userDetails,
                                                       Pageable pageable) {
        Page<ListingDto> listings = listingService.getMyListings(userDetails.getUsername(), pageable);
        return ApiResponse.success(listings, "User listings retrieved");
    }

    @PostMapping("/listings/{id}/images")
    public ApiResponse<ListingDto> addImage(@AuthenticationPrincipal UserDetails userDetails,
                                            @PathVariable String id,
                                            @Valid @RequestBody com.roomsync.listing.application.PhotoConfirmRequest request,
                                            @RequestParam(defaultValue = "1") int displayOrder) {
        ListingDto listing = listingService.addImage(userDetails.getUsername(), id, request, displayOrder);
        return ApiResponse.success(listing, "Image added to listing");
    }

    // Admin endpoints

    @PutMapping("/admin/listings/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ListingDto> approveListing(@AuthenticationPrincipal UserDetails userDetails,
                                                  @PathVariable String id) {
        ListingDto listing = listingService.approveListing(userDetails.getUsername(), id);
        return ApiResponse.success(listing, "Listing approved");
    }

    @PutMapping("/admin/listings/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ListingDto> rejectListing(@AuthenticationPrincipal UserDetails userDetails,
                                                 @PathVariable String id,
                                                 @Valid @RequestBody RejectListingRequest request) {
        ListingDto listing = listingService.rejectListing(userDetails.getUsername(), id, request);
        return ApiResponse.success(listing, "Listing rejected");
    }
}
