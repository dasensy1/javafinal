package com.university.blog.service;

import com.university.blog.domain.User;
import com.university.blog.exception.RateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateLimitServiceTest {

    @Mock StringRedisTemplate redisTemplate;
    @Mock ValueOperations<String, String> valueOps;

    @InjectMocks RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(rateLimitService, "rateLimitPrefix", "rate:user:");
        ReflectionTestUtils.setField(rateLimitService, "guestLimit", 5);
        ReflectionTestUtils.setField(rateLimitService, "userLimit", 50);
        ReflectionTestUtils.setField(rateLimitService, "editorLimit", 200);
        ReflectionTestUtils.setField(rateLimitService, "adminLimit", -1);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
    }

    @Test
    void checkAndIncrement_adminIsUnlimited() {
        assertThatNoException().isThrownBy(
                () -> rateLimitService.checkAndIncrement(1L, User.Role.ADMIN));
        verify(valueOps, never()).increment(any());
    }

    @Test
    void checkAndIncrement_allowsWhenUnderLimit() {
        when(valueOps.increment(anyString())).thenReturn(1L);

        assertThatNoException().isThrownBy(
                () -> rateLimitService.checkAndIncrement(1L, User.Role.USER));
    }

    @Test
    void checkAndIncrement_throwsWhenOverLimit() {
        when(valueOps.increment(anyString())).thenReturn(6L);

        assertThatThrownBy(() -> rateLimitService.checkAndIncrement(1L, User.Role.GUEST))
                .isInstanceOf(RateLimitExceededException.class)
                .hasMessageContaining("limit");
    }

    @Test
    void checkAndIncrement_setsTtlOnFirstRequest() {
        when(valueOps.increment(anyString())).thenReturn(1L);

        rateLimitService.checkAndIncrement(1L, User.Role.USER);

        verify(redisTemplate).expire(anyString(), any());
    }
}
