package com.roomsync.search.presentation;

import com.roomsync.search.application.SearchService;
import com.roomsync.search.domain.ListingDocument;
import com.roomsync.shared.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/listings")
    public ApiResponse<Page<ListingDocument>> searchListings(Pageable pageable) {
        Page<ListingDocument> results = searchService.searchListings(pageable);
        return ApiResponse.success(results, "Search results retrieved");
    }
}
