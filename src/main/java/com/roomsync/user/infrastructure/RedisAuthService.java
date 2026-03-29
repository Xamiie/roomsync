package com.roomsync.user.infrastructure;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RedisAuthService {

    private final StringRedisTemplate redisTemplate;

    public void storeRefreshToken(String userId, String token, Duration duration) {
        String hash = hashToken(token);
        redisTemplate.opsForValue().set("refresh:" + userId, hash, duration);
    }

    public boolean validateAndInvalidateRefreshToken(String userId, String token) {
        String hash = hashToken(token);
        String key = "refresh:" + userId;
        String storedHash = redisTemplate.opsForValue().get(key);
        if (storedHash != null && storedHash.equals(hash)) {
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }

    public void invalidateRefreshToken(String userId) {
        redisTemplate.delete("refresh:" + userId);
    }

    public void storeOtp(String userId, String otp, Duration duration) {
        redisTemplate.opsForValue().set("otp:" + userId, otp, duration);
    }

    public boolean validateAndInvalidateOtp(String userId, String otp) {
        String key = "otp:" + userId;
        String storedOtp = redisTemplate.opsForValue().get(key);
        if (storedOtp != null && storedOtp.equals(otp)) {
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }

    public void storePasswordResetToken(String token, String userId, Duration duration) {
        redisTemplate.opsForValue().set("pwd_reset:" + token, userId, duration);
    }

    public String validateAndInvalidatePasswordResetToken(String token) {
        String key = "pwd_reset:" + token;
        String userId = redisTemplate.opsForValue().get(key);
        if (userId != null) {
            redisTemplate.delete(key);
            return userId;
        }
        return null;
    }

    public int incrementLoginAttempts(String ip, Duration duration) {
        String key = "login_attempts:" + ip;
        Long attempts = redisTemplate.opsForValue().increment(key);
        if (attempts != null && attempts == 1) {
            redisTemplate.expire(key, duration);
        }
        return attempts != null ? attempts.intValue() : 0;
    }

    public void resetLoginAttempts(String ip) {
        redisTemplate.delete("login_attempts:" + ip);
    }

    public void lockAccount(String userId, Duration duration) {
        redisTemplate.opsForValue().set("account_lock:" + userId, "LOCKED", duration);
    }

    public boolean isAccountLocked(String userId) {
        return Boolean.TRUE.equals(redisTemplate.hasKey("account_lock:" + userId));
    }

    public void unlockAccount(String userId) {
        redisTemplate.delete("account_lock:" + userId);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Failed to hash token", e);
        }
    }
}
