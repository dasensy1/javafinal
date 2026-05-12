package com.university.blog.service;

import com.university.blog.domain.User;
import com.university.blog.dto.request.LoginRequest;
import com.university.blog.dto.request.RefreshTokenRequest;
import com.university.blog.dto.request.RegisterRequest;
import com.university.blog.dto.response.AuthResponse;
import com.university.blog.exception.DuplicateResourceException;
import com.university.blog.exception.InvalidTokenException;
import com.university.blog.exception.ResourceNotFoundException;
import com.university.blog.kafka.AuditEventProducer;
import com.university.blog.repository.UserRepository;
import com.university.blog.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuditEventProducer auditEventProducer;

    @InjectMocks AuthService authService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "accessTokenExpiration", 86400000L);
    }

    @Test
    void register_successfullyCreatesUser() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            ReflectionTestUtils.setField(u, "id", 1L);
            return u;
        });
        when(jwtService.generateAccessToken(any(), any(), any())).thenReturn("access-token");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh-token");

        AuthResponse response = authService.register(new RegisterRequest("test@example.com", "password123"));

        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.refreshToken()).isEqualTo("refresh-token");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_throwsDuplicateException_whenEmailExists() {
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("existing@example.com", "pass12345")))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("existing@example.com");
    }

    @Test
    void login_successfullyAuthenticates() {
        User user = User.builder()
                .id(1L).email("user@example.com").passwordHash("hashed").role(User.Role.USER).build();
        when(userRepository.findByEmailAndDeletedAtIsNull("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashed")).thenReturn(true);
        when(jwtService.generateAccessToken(any(), any(), any())).thenReturn("access");
        when(jwtService.generateRefreshToken(any())).thenReturn("refresh");

        AuthResponse response = authService.login(new LoginRequest("user@example.com", "password"));

        assertThat(response.accessToken()).isEqualTo("access");
    }

    @Test
    void login_throwsNotFound_whenInvalidCredentials() {
        when(userRepository.findByEmailAndDeletedAtIsNull("bad@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("bad@example.com", "pass")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void login_throwsNotFound_whenPasswordMismatch() {
        User user = User.builder()
                .id(1L).email("user@example.com").passwordHash("hashed").role(User.Role.USER).build();
        when(userRepository.findByEmailAndDeletedAtIsNull("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("user@example.com", "wrong")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void refresh_throwsInvalidToken_whenTokenInvalid() {
        when(jwtService.validateRefreshToken("bad-token")).thenReturn(false);

        assertThatThrownBy(() -> authService.refresh(new RefreshTokenRequest("bad-token")))
                .isInstanceOf(InvalidTokenException.class);
    }
}
