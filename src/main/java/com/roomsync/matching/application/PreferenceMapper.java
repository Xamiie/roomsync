package com.roomsync.matching.application;

import com.roomsync.matching.domain.PreferenceProfile;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PreferenceMapper {
    PreferenceDto toDto(PreferenceProfile profile);
}
