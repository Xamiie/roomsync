package com.roomsync.search.application;

import com.roomsync.search.domain.ListingDocument;
import com.roomsync.search.domain.ListingSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final ListingSearchRepository listingSearchRepository;

    public Page<ListingDocument> searchListings(Pageable pageable) {
        // In a real application, here we would build an Elasticsearch NativeSearchQuery
        // For simplicity and to fit in memory, we just use the repository directly
        return listingSearchRepository.findByStatusAndDeletedAtIsNull("ACTIVE", pageable);
    }
}
