package com.roomsync.user.application;

import com.roomsync.user.UserApi;
import com.roomsync.user.Gender;
import com.roomsync.user.domain.User;
import com.roomsync.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserApiImpl implements UserApi {

    private final UserRepository userRepository;

    @Override
    public UserLocationDto getUserLocation(String userId) {
        User user = userRepository.findByIdAndNotDeleted(UUID.fromString(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserLocationDto(user.getCountryName(), user.getCountryCode(), user.getCurrencyCode(), user.getCurrencySymbol());
    }

    @Override
    public Gender getUserGender(String userId) {
        return userRepository.findByIdAndNotDeleted(UUID.fromString(userId))
                .map(user -> user.getGender())
                .orElse(null);
    }

    @Override
    public UserSearchDto getUserForSearch(String userId) {
        User user = userRepository.findByIdAndNotDeleted(UUID.fromString(userId)).orElse(null);
        if (user == null) return null;

        return new UserSearchDto(
                user.getFirstName(),
                user.getLastName(),
                user.getBio(),
                user.getCity(),
                user.getState(),
                user.getCountryCode()
        );
    }
}
