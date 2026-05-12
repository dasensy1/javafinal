package com.university.blog.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;

@Service
@Slf4j
public class JwtService {

    private final SecretKey signingKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;
    private final StringRedisTemplate redisTemplate;
    private final String refreshTokenPrefix;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration}") long accessTokenExpiration,
            @Value("${app.jwt.refresh-token-expiration}") long refreshTokenExpiration,
            @Value("${app.redis.refresh-token-prefix}") String refreshTokenPrefix,
            StringRedisTemplate redisTemplate) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
        this.refreshTokenPrefix = refreshTokenPrefix;
        this.redisTemplate = redisTemplate;
    }

    public String generateAccessToken(Long userId, String email, String role) {
        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
                .signWith(signingKey)
                .compact();
    }

    public String generateRefreshToken(Long userId) {
        String tokenId = UUID.randomUUID().toString();
        String key = refreshTokenPrefix + userId + ":" + tokenId;
        redisTemplate.opsForValue().set(key, String.valueOf(userId),
                Duration.ofMillis(refreshTokenExpiration));

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("tokenId", tokenId)
                .claim("type", "refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
                .signWith(signingKey)
                .compact();
    }

    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }

    public boolean validateRefreshToken(String refreshToken) {
        try {
            Claims claims = extractClaims(refreshToken);
            if (!"refresh".equals(claims.get("type"))) return false;

            String userId = claims.getSubject();
            String tokenId = claims.get("tokenId", String.class);
            String key = refreshTokenPrefix + userId + ":" + tokenId;
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public void invalidateRefreshToken(String refreshToken) {
        try {
            Claims claims = extractClaims(refreshToken);
            String userId = claims.getSubject();
            String tokenId = claims.get("tokenId", String.class);
            String key = refreshTokenPrefix + userId + ":" + tokenId;
            redisTemplate.delete(key);
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Could not invalidate refresh token: {}", e.getMessage());
        }
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        return extractClaims(token).get("userId", Long.class);
    }

    public String extractRole(String token) {
        return extractClaims(token).get("role", String.class);
    }

    public Long extractUserIdFromRefreshToken(String refreshToken) {
        return Long.parseLong(extractClaims(refreshToken).getSubject());
    }
}
