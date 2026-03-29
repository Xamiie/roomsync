package com.roomsync.user.application;

import com.roomsync.shared.exception.UserException;
import com.roomsync.user.domain.User;
import com.roomsync.user.domain.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final com.roomsync.user.infrastructure.RedisAuthService redisAuthService;

    @Transactional(readOnly = true)
    public UserDto getMe(String userId) {
        User user = findUserById(userId);
        return userMapper.toDto(user);
    }

    @Transactional
    public UserDto updateMe(String userId, UpdateProfileRequest request) {
        User user = findUserById(userId);

        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.dateOfBirth() != null) user.setDateOfBirth(request.dateOfBirth());
        if (request.phoneNumber() != null) user.setPhoneNumber(request.phoneNumber());
        if (request.city() != null) user.setCity(request.city());
        if (request.state() != null) user.setState(request.state());
        if (request.bio() != null) user.setBio(request.bio());
        if (request.gender() != null) user.setGender(request.gender());
        if (request.occupation() != null) user.setOccupation(request.occupation());

        user = userRepository.save(user);

        eventPublisher.publishEvent(new com.roomsync.user.UserProfileUpdatedEvent(user.getId()));

        return userMapper.toDto(user);
    }

    @Transactional
    public UserDto confirmPhoto(String userId, PhotoConfirmRequest request) {
        User user = findUserById(userId);

        try {
            URI uri = new URI(request.secureUrl());
            if (!"res.cloudinary.com".equals(uri.getHost())) {
                throw new UserException("USR_004", "Invalid photo URL domain", HttpStatus.BAD_REQUEST);
            }
        } catch (URISyntaxException e) {
            throw new UserException("USR_004", "Invalid photo URL format", HttpStatus.BAD_REQUEST);
        }

        user.setProfileImageUrl(request.secureUrl());
        user = userRepository.save(user);

        eventPublisher.publishEvent(new com.roomsync.user.UserProfileUpdatedEvent(user.getId()));

        return userMapper.toDto(user);
    }

    @Transactional(readOnly = true)
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAllNotDeleted(pageable).map(userMapper::toDto);
    }

    @Transactional
    public void lockUser(String adminId, String userId) {
        User user = findUserById(userId);
        user.setAccountLockedUntil(java.time.Instant.now().plus(Duration.ofDays(365 * 10))); // lock practically forever or until unlock
        userRepository.save(user);
        redisAuthService.lockAccount(userId, Duration.ofDays(365 * 10));
    }

    @Transactional
    public void unlockUser(String adminId, String userId) {
        User user = findUserById(userId);
        user.setAccountLockedUntil(null);
        user.setLoginFailedAttempts(0);
        userRepository.save(user);
        redisAuthService.unlockAccount(userId);
    }

    private User findUserById(String userId) {
        return userRepository.findByIdAndNotDeleted(UUID.fromString(userId))
                .orElseThrow(() -> new UserException("USR_002", "User not found", HttpStatus.NOT_FOUND));
    }
}
