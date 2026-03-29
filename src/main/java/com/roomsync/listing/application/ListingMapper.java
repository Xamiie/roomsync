package com.roomsync.listing.application;

import com.roomsync.listing.domain.Listing;
import com.roomsync.listing.domain.ListingImage;
import com.roomsync.listing.domain.ListingView;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ListingMapper {
    ListingDto toDto(Listing listing);
    ListingImageDto toDto(ListingImage image);
    ListingViewDto toDto(ListingView view);
}
