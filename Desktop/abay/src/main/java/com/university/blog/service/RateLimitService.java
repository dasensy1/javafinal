package com.university.blog.service;

import com.university.blog.domain.User;
import com.university.blog.exception.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateLimitService {

    private final StringRedisTemplate redisTemplate;

    @Value("${app.redis.rate-limit-prefix}")
    private String rateLimitPrefix;

    @Value("${app.rate-limit.guest}")
    private int guestLimit;

    @Value("${app.rate-limit.user}")
    private int userLimit;

    @Value("${app.rate-limit.editor}")
    private int editorLimit;

    @Value("${app.rate-limit.admin}")
    private int adminLimit;

    private static final Map<User.Role, String> LIMIT_MAP = Map.of();

    public void checkAndIncrement(Long userId, User.Role role) {
        int limit = getLimit(role);
        if (limit == -1) return; // unlimited

        String key = buildKey(userId);
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == 1) {
            // First request today — set TTL until end of day (UTC)
            long secondsUntilMidnight = secondsUntilEndOfDay();
            redisTemplate.expire(key, Duration.ofSeconds(secondsUntilMidnight));
        }

        if (count != null && count > limit) {
            throw new RateLimitExceededException(
                    String.format("Daily AI request limit (%d) exceeded for role %s", limit, role));
        }
    }

    public long getCurrentCount(Long userId) {
        String key = buildKey(userId);
        String value = redisTemplate.opsForValue().get(key);
        return value != null ? Long.parseLong(value) : 0;
    }

    private int getLimit(User.Role role) {
        return switch (role) {
            case GUEST -> guestLimit;
            case USER -> userLimit;
            case EDITOR -> editorLimit;
            case ADMIN -> adminLimit;
        };
    }

    private String buildKey(Long userId) {
        return rateLimitPrefix + userId + ":day:" + LocalDate.now(ZoneOffset.UTC);
    }

    private long secondsUntilEndOfDay() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now(ZoneOffset.UTC);
        java.time.LocalDateTime endOfDay = now.toLocalDate().plusDays(1).atStartOfDay();
        return java.time.Duration.between(now, endOfDay).getSeconds();
    }
}
