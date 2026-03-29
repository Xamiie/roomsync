package com.roomsync.search.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface ListingSearchRepository extends ElasticsearchRepository<ListingDocument, UUID> {
    Page<ListingDocument> findByStatusAndDeletedAtIsNull(String status, Pageable pageable);
}
