package com.roomsync.user;

import com.roomsync.user.Gender;

public interface UserApi {
    UserLocationDto getUserLocation(String userId);
    Gender getUserGender(String userId);
    UserSearchDto getUserForSearch(String userId);

    record UserLocationDto(String countryName, String countryCode, String currencyCode, String currencySymbol) {}
    record UserSearchDto(String firstName, String lastName, String bio, String city, String state, String countryCode) {}
}
