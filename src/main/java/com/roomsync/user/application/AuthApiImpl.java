package com.roomsync.user.application;

import com.roomsync.user.AuthApi;
import com.roomsync.user.infrastructure.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthApiImpl implements AuthApi {

    private final JwtProvider jwtProvider;

    @Override
    public boolean validateAccessToken(String token) {
        return jwtProvider.validateAccessToken(token);
    }

    @Override
    public String getUserIdFromToken(String token) {
        return jwtProvider.getUserIdFromToken(token);
    }
}
