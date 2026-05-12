package com.university.blog.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.blog.adapter.llm.LlmAdapter;
import com.university.blog.adapter.llm.LlmAdapterFactory;
import com.university.blog.adapter.llm.LlmConfig;
import com.university.blog.adapter.llm.LlmResponse;
import com.university.blog.domain.AiRequest;
import com.university.blog.domain.Post;
import com.university.blog.domain.User;
import com.university.blog.dto.request.AiQueryRequest;
import com.university.blog.dto.response.AiQueryResponse;
import com.university.blog.exception.ResourceNotFoundException;
import com.university.blog.repository.AiRequestRepository;
import com.university.blog.repository.PostRepository;
import com.university.blog.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiQueryService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final AiRequestRepository aiRequestRepository;
    private final LlmAdapterFactory llmAdapterFactory;
    private final RateLimitService rateLimitService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.redis.ai-cache-prefix}")
    private String cachePrefix;

    @Value("${app.redis.cache-ttl}")
    private long cacheTtl;

    @Value("${app.llm.default-provider}")
    private String defaultProvider;

    @Value("${app.llm.openai.api-key:}")
    private String openAiApiKey;

    @Value("${app.llm.openai.default-model}")
    private String defaultModel;

    @Transactional
    public AiQueryResponse query(Long userId, AiQueryRequest request) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        rateLimitService.checkAndIncrement(userId, user.getRole());

        String prompt = buildPrompt(request);
        LlmConfig config = buildConfig();
        String cacheKey = buildCacheKey(prompt, config.getModel(), user.getRole().name());

        // 1. Cache lookup
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            String cachedContent = cached.toString();
            AiRequest aiRequest = saveRequest(user, prompt, cachedContent, config.getModel(), 0, true, 0L);
            return AiQueryResponse.from(aiRequest);
        }

        // 2. LLM call
        long start = System.currentTimeMillis();
        LlmAdapter adapter = llmAdapterFactory.getAdapter(config.getProvider());
        LlmResponse llmResponse = adapter.query(prompt, config);
        long duration = System.currentTimeMillis() - start;

        // 3. Store in Redis cache
        redisTemplate.opsForValue().set(cacheKey, llmResponse.getContent(), Duration.ofSeconds(cacheTtl));

        // 4. Persist to DB
        AiRequest aiRequest = saveRequest(user, prompt, llmResponse.getContent(),
                llmResponse.getModelUsed(), llmResponse.getTokensUsed(), false, duration);

        return AiQueryResponse.from(aiRequest);
    }

    @Transactional(readOnly = true)
    public Page<AiQueryResponse> getHistory(Long userId, Pageable pageable) {
        return aiRequestRepository.findAllByUserIdOrderByRequestedAtDesc(userId, pageable)
                .map(AiQueryResponse::from);
    }

    @Transactional(readOnly = true)
    public AiQueryResponse getHistoryItem(Long userId, Long requestId) {
        return aiRequestRepository.findByIdAndUserId(requestId, userId)
                .map(AiQueryResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("AI request", requestId));
    }

    private String buildPrompt(AiQueryRequest request) {
        return switch (request.type()) {
            case SUMMARY -> {
                Post post = request.postId() != null
                        ? postRepository.findById(request.postId())
                                .orElseThrow(() -> new ResourceNotFoundException("Post", request.postId()))
                        : null;
                yield post != null
                        ? "Summarize this blog post in 2-3 sentences:\n\n" + post.getBody()
                        : request.prompt();
            }
            case TAGS -> {
                Post post = request.postId() != null
                        ? postRepository.findById(request.postId())
                                .orElseThrow(() -> new ResourceNotFoundException("Post", request.postId()))
                        : null;
                yield post != null
                        ? "Generate 5 relevant tags for this post, comma-separated:\n\nTitle: " + post.getTitle() + "\n\n" + post.getBody()
                        : request.prompt();
            }
            case CUSTOM -> request.prompt();
        };
    }

    @Value("${app.redis.llm-config-key}")
    private String llmConfigKey;

    @SuppressWarnings("unchecked")
    private LlmConfig buildConfig() {
        Object stored = redisTemplate.opsForValue().get(llmConfigKey);
        if (stored instanceof java.util.Map<?, ?> rawMap) {
            java.util.Map<String, Object> map = (java.util.Map<String, Object>) rawMap;
            Object providerVal = map.get("provider");
            Object modelVal = map.get("model");
            String provider = providerVal != null ? providerVal.toString() : defaultProvider;
            String model = modelVal != null ? modelVal.toString() : defaultModel;
            Object temp = map.get("temperature");
            Object maxTok = map.get("maxTokens");
            return LlmConfig.builder()
                    .provider(provider)
                    .model(model)
                    .temperature(temp instanceof Number ? ((Number) temp).doubleValue() : 0.7)
                    .maxTokens(maxTok instanceof Number ? ((Number) maxTok).intValue() : 1000)
                    .apiKey(openAiApiKey)
                    .build();
        }
        return LlmConfig.builder()
                .provider(defaultProvider)
                .model(defaultModel)
                .temperature(0.7)
                .maxTokens(1000)
                .apiKey(openAiApiKey)
                .build();
    }

    private AiRequest saveRequest(User user, String prompt, String response,
                                   String model, int tokens, boolean cached, long durationMs) {
        AiRequest req = AiRequest.builder()
                .user(user)
                .prompt(prompt)
                .response(response)
                .modelUsed(model)
                .tokensUsed(tokens)
                .cached(cached)
                .durationMs(durationMs)
                .build();
        return aiRequestRepository.save(req);
    }

    private String buildCacheKey(String prompt, String model, String role) {
        try {
            String input = prompt + "|" + model + "|" + role;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return cachePrefix + HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
