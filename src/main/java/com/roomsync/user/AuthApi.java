package com.roomsync.user;

public interface AuthApi {
    boolean validateAccessToken(String token);
    String getUserIdFromToken(String token);
}
