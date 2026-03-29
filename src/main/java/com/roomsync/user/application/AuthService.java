package com.roomsync.user.application;

import com.roomsync.shared.exception.AuthException;
import com.roomsync.shared.exception.UserException;
import com.roomsync.user.domain.User;
import com.roomsync.user.domain.UserRepository;
import com.roomsync.user.domain.UserStatus;
import com.roomsync.user.infrastructure.GeoIpClient;
import com.roomsync.user.infrastructure.JwtProvider;
import com.roomsync.user.infrastructure.RedisAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final GeoIpClient geoIpClient;
    private final JwtProvider jwtProvider;
    private final RedisAuthService redisAuthService;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void register(RegisterRequest request, String ipAddress) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new UserException("USR_001", "Email is already in use", HttpStatus.CONFLICT);
        }

        GeoIpClient.GeoIpResult geoIpResult = geoIpClient.detect(ipAddress);
        if ("0:0:0:0:0:0:0:1".equals(ipAddress) || "127.0.0.1".equals(ipAddress) || ipAddress == null) {
            geoIpResult = new GeoIpClient.GeoIpResult("Nigeria", "NG", "NGN", "₦");
        }

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .countryName(geoIpResult.countryName())
                .countryCode(geoIpResult.countryCode())
                .currencyCode(geoIpResult.currencyCode())
                .currencySymbol(geoIpResult.currencySymbol())
                .registrationIp(ipAddress)
                .build();

        user = userRepository.save(user);

        // Generate and send OTP (mocked for now)
        String otp = "123456";
        redisAuthService.storeOtp(user.getId().toString(), otp, Duration.ofMinutes(15));

        eventPublisher.publishEvent(new com.roomsync.user.UserCreatedEvent(user.getId()));
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new AuthException("AUTH_001", "Invalid credentials", HttpStatus.UNAUTHORIZED));

        if (redisAuthService.isAccountLocked(user.getId().toString())) {
            throw new AuthException("AUTH_002", "Account is locked", HttpStatus.FORBIDDEN);
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            int attempts = redisAuthService.incrementLoginAttempts(ipAddress, Duration.ofMinutes(15));
            if (attempts >= 5) {
                redisAuthService.lockAccount(user.getId().toString(), Duration.ofMinutes(15));
                user.setAccountLockedUntil(Instant.now().plus(Duration.ofMinutes(15)));
                userRepository.save(user);
            }
            throw new AuthException("AUTH_001", "Invalid credentials", HttpStatus.UNAUTHORIZED);
        }

        if (user.getEmailVerifiedAt() == null) {
            throw new AuthException("AUTH_004", "Email not verified", HttpStatus.FORBIDDEN);
        }

        redisAuthService.resetLoginAttempts(ipAddress);
        user.setLastLoginAt(Instant.now());
        user.setLoginFailedAttempts(0);
        user.setLastIp(ipAddress);
        userRepository.save(user);

        String accessToken = jwtProvider.generateAccessToken(user.getId().toString(), user.getUserRole().name());
        String rawRefreshToken = jwtProvider.generateRefreshToken();
        // Pack userId into refreshToken for opaque lookup
        String refreshToken = user.getId().toString() + ":" + rawRefreshToken;

        redisAuthService.storeRefreshToken(user.getId().toString(), rawRefreshToken, Duration.ofDays(jwtProvider.getRefreshTokenExpirationDays()));

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userMapper.toDto(user))
                .build();
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest request) {
        String[] parts = request.refreshToken().split(":");
        if (parts.length != 2) {
            throw new AuthException("AUTH_006", "Invalid refresh token format", HttpStatus.BAD_REQUEST);
        }
        String userId = parts[0];
        String rawToken = parts[1];

        if (!redisAuthService.validateAndInvalidateRefreshToken(userId, rawToken)) {
            throw new AuthException("AUTH_007", "Invalid or expired refresh token", HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository.findByIdAndNotDeleted(UUID.fromString(userId))
                .orElseThrow(() -> new UserException("USR_002", "User not found", HttpStatus.NOT_FOUND));

        String newAccessToken = jwtProvider.generateAccessToken(user.getId().toString(), user.getUserRole().name());
        String newRawRefreshToken = jwtProvider.generateRefreshToken();
        String newRefreshToken = user.getId().toString() + ":" + newRawRefreshToken;

        redisAuthService.storeRefreshToken(user.getId().toString(), newRawRefreshToken, Duration.ofDays(jwtProvider.getRefreshTokenExpirationDays()));

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .user(userMapper.toDto(user))
                .build();
    }

    @Transactional
    public void logout(String userId) {
        redisAuthService.invalidateRefreshToken(userId);
    }

    @Transactional
    public void verifyOtp(VerifyOtpRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UserException("USR_002", "User not found", HttpStatus.NOT_FOUND));

        if (!redisAuthService.validateAndInvalidateOtp(user.getId().toString(), request.otp())) {
            throw new AuthException("AUTH_005", "Invalid or expired OTP", HttpStatus.BAD_REQUEST);
        }

        user.setEmailVerifiedAt(Instant.now());
        user.setUserStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Transactional
    public void resendOtp(ResendOtpRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UserException("USR_002", "User not found", HttpStatus.NOT_FOUND));

        if (user.getEmailVerifiedAt() != null) {
            throw new UserException("USR_003", "Email is already verified", HttpStatus.BAD_REQUEST);
        }

        String otp = "123456"; // MOCK
        redisAuthService.storeOtp(user.getId().toString(), otp, Duration.ofMinutes(15));
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            redisAuthService.storePasswordResetToken(token, user.getId().toString(), Duration.ofMinutes(10));
            // Send email
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String userId = redisAuthService.validateAndInvalidatePasswordResetToken(request.token());
        if (userId == null) {
            throw new AuthException("AUTH_008", "Invalid or expired password reset token", HttpStatus.BAD_REQUEST);
        }

        User user = userRepository.findByIdAndNotDeleted(UUID.fromString(userId))
                .orElseThrow(() -> new UserException("USR_002", "User not found", HttpStatus.NOT_FOUND));

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        redisAuthService.invalidateRefreshToken(userId);
    }
}
