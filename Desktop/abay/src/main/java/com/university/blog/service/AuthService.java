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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditEventProducer auditEventProducer;

    @Value("${app.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already registered: " + request.email());
        }

        User user = User.builder()
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(User.Role.USER)
                .requestLimit(50)
                .build();

        userRepository.save(user);
        auditEventProducer.send(user.getId(), "USER_REGISTERED", "User", user.getId(), null);

        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailAndDeletedAtIsNull(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResourceNotFoundException("Invalid credentials");
        }

        auditEventProducer.send(user.getId(), "USER_LOGIN", "User", user.getId(), null);
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshTokenRequest request) {
        if (!jwtService.validateRefreshToken(request.refreshToken())) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        Long userId = jwtService.extractUserIdFromRefreshToken(request.refreshToken());
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        jwtService.invalidateRefreshToken(request.refreshToken());
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        return AuthResponse.of(accessToken, refreshToken, accessTokenExpiration / 1000);
    }
}
