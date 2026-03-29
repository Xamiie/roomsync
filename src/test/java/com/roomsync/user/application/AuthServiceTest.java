package com.roomsync.user.application;

import com.roomsync.shared.exception.UserException;
import com.roomsync.user.domain.User;
import com.roomsync.user.domain.UserRepository;
import com.roomsync.user.infrastructure.GeoIpClient;
import com.roomsync.user.infrastructure.JwtProvider;
import com.roomsync.user.infrastructure.RedisAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private GeoIpClient geoIpClient;
    @Mock
    private JwtProvider jwtProvider;
    @Mock
    private RedisAuthService redisAuthService;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerShouldThrowIfEmailExists() {
        RegisterRequest request = new RegisterRequest("John", "Doe", "test@example.com", "password", null);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(User.builder().build()));

        assertThrows(UserException.class, () -> authService.register(request, "127.0.0.1"));
    }

    @Test
    void registerShouldSaveUserAndPublishEvent() {
        RegisterRequest request = new RegisterRequest("John", "Doe", "test@example.com", "password", null);
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(geoIpClient.detect("127.0.0.1")).thenReturn(new GeoIpClient.GeoIpResult("Nigeria", "NG", "NGN", "₦"));
        when(passwordEncoder.encode("password")).thenReturn("encoded");

        User savedUser = User.builder().build();
        savedUser.setId(UUID.randomUUID());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        authService.register(request, "127.0.0.1");

        verify(userRepository).save(any(User.class));
        verify(eventPublisher).publishEvent(any(com.roomsync.user.UserCreatedEvent.class));
    }
}
