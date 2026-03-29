package com.roomsync.search.domain;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.UUID;

public interface UserSearchRepository extends ElasticsearchRepository<UserDocument, UUID> {
}
