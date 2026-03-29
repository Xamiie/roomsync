package com.roomsync.user.application;

import com.roomsync.user.domain.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @org.mapstruct.Mapping(target = "isVerified", source = "verified")
    UserDto toDto(User user);
}
