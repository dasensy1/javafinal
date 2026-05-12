package com.university.blog.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.blog.adapter.llm.LlmAdapter;
import com.university.blog.adapter.llm.LlmAdapterFactory;
import com.university.blog.adapter.llm.LlmResponse;
import com.university.blog.domain.AiRequest;
import com.university.blog.domain.User;
import com.university.blog.dto.request.AiQueryRequest;
import com.university.blog.dto.response.AiQueryResponse;
import com.university.blog.exception.RateLimitExceededException;
import com.university.blog.repository.AiRequestRepository;
import com.university.blog.repository.PostRepository;
import com.university.blog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiQueryServiceTest {

    @Mock UserRepository userRepository;
    @Mock PostRepository postRepository;
    @Mock AiRequestRepository aiRequestRepository;
    @Mock LlmAdapterFactory llmAdapterFactory;
    @Mock RateLimitService rateLimitService;
    @Mock RedisTemplate<String, Object> redisTemplate;
    @Mock ValueOperations<String, Object> valueOps;
    @Mock LlmAdapter llmAdapter;

    @InjectMocks AiQueryService aiQueryService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(aiQueryService, "cachePrefix", "ai:cache:");
        ReflectionTestUtils.setField(aiQueryService, "cacheTtl", 3600L);
        ReflectionTestUtils.setField(aiQueryService, "defaultProvider", "openai");
        ReflectionTestUtils.setField(aiQueryService, "openAiApiKey", "test-key");
        ReflectionTestUtils.setField(aiQueryService, "defaultModel", "gpt-4o-mini");
        ReflectionTestUtils.setField(aiQueryService, "objectMapper", objectMapper);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
    }

    @Test
    void query_returnsCachedResponse_whenCacheHit() {
        User user = User.builder().id(1L).email("u@e.com").role(User.Role.USER).build();
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(valueOps.get(anyString())).thenReturn("Cached response");

        AiRequest saved = AiRequest.builder()
                .id(1L).user(user).prompt("test").response("Cached response")
                .modelUsed("gpt-4o-mini").tokensUsed(0).cached(true).durationMs(0L).build();
        when(aiRequestRepository.save(any())).thenReturn(saved);

        AiQueryResponse response = aiQueryService.query(1L,
                new AiQueryRequest("test prompt", null, AiQueryRequest.QueryType.CUSTOM));

        assertThat(response.cached()).isTrue();
        verify(llmAdapterFactory, never()).getAdapter(any());
    }

    @Test
    void query_callsLlm_whenCacheMiss() {
        User user = User.builder().id(1L).email("u@e.com").role(User.Role.USER).build();
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        when(valueOps.get(anyString())).thenReturn(null);
        when(llmAdapterFactory.getAdapter("openai")).thenReturn(llmAdapter);
        when(llmAdapter.query(any(), any())).thenReturn(
                LlmResponse.builder().content("LLM result").modelUsed("gpt-4o-mini").tokensUsed(100).durationMs(500).build());

        AiRequest saved = AiRequest.builder()
                .id(1L).user(user).prompt("test").response("LLM result")
                .modelUsed("gpt-4o-mini").tokensUsed(100).cached(false).durationMs(500L).build();
        when(aiRequestRepository.save(any())).thenReturn(saved);

        AiQueryResponse response = aiQueryService.query(1L,
                new AiQueryRequest("test prompt", null, AiQueryRequest.QueryType.CUSTOM));

        assertThat(response.cached()).isFalse();
        assertThat(response.response()).isEqualTo("LLM result");
        verify(valueOps).set(anyString(), eq("LLM result"), any());
    }

    @Test
    void query_propagatesRateLimitException() {
        User user = User.builder().id(1L).email("u@e.com").role(User.Role.GUEST).build();
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(user));
        doThrow(new RateLimitExceededException("Limit exceeded"))
                .when(rateLimitService).checkAndIncrement(1L, User.Role.GUEST);

        assertThatThrownBy(() -> aiQueryService.query(1L,
                new AiQueryRequest("test", null, AiQueryRequest.QueryType.CUSTOM)))
                .isInstanceOf(RateLimitExceededException.class);
    }
}
