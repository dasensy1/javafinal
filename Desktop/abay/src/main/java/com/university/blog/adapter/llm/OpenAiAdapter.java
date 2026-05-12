package com.university.blog.adapter.llm;

import com.university.blog.exception.LlmException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class OpenAiAdapter implements LlmAdapter {

    private static final String PROVIDER = "openai";

    private final WebClient webClient;
    private final String defaultBaseUrl;
    private final String defaultModel;
    private final Duration timeout;

    public OpenAiAdapter(
            WebClient.Builder builder,
            @Value("${app.llm.openai.base-url}") String defaultBaseUrl,
            @Value("${app.llm.openai.default-model}") String defaultModel,
            @Value("${app.llm.openai.timeout}") Duration timeout) {
        this.webClient = builder.build();
        this.defaultBaseUrl = defaultBaseUrl;
        this.defaultModel = defaultModel;
        this.timeout = timeout;
    }

    @Override
    public LlmResponse query(String prompt, LlmConfig config) {
        String baseUrl = config.getBaseUrl() != null ? config.getBaseUrl() : defaultBaseUrl;
        String model = config.getModel() != null ? config.getModel() : defaultModel;
        String apiKey = config.getApiKey();

        if (apiKey == null || apiKey.isBlank()) {
            throw new LlmException("OpenAI API key is not configured");
        }

        long start = System.currentTimeMillis();

        try {
            Map<?, ?> responseBody = webClient.post()
                    .uri(baseUrl + "/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(buildRequest(prompt, model, config))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(timeout)
                    .block();

            return parseResponse(responseBody, model, System.currentTimeMillis() - start);
        } catch (WebClientResponseException e) {
            log.error("OpenAI API error: status={}", e.getStatusCode());
            throw new LlmException("OpenAI API returned error: " + e.getStatusCode(), e);
        } catch (Exception e) {
            log.error("OpenAI request failed", e);
            throw new LlmException("Failed to call OpenAI API", e);
        }
    }

    private Map<String, Object> buildRequest(String prompt, String model, LlmConfig config) {
        return Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", prompt)),
                "temperature", config.getTemperature() != null ? config.getTemperature() : 0.7,
                "max_tokens", config.getMaxTokens() != null ? config.getMaxTokens() : 1000
        );
    }

    @SuppressWarnings("unchecked")
    private LlmResponse parseResponse(Map<?, ?> body, String model, long durationMs) {
        if (body == null) throw new LlmException("Empty response from OpenAI");

        List<Map<?, ?>> choices = (List<Map<?, ?>>) body.get("choices");
        if (choices == null || choices.isEmpty()) throw new LlmException("No choices in OpenAI response");

        Map<?, ?> message = (Map<?, ?>) choices.get(0).get("message");
        String content = (String) message.get("content");

        Map<?, ?> usage = (Map<?, ?>) body.get("usage");
        int tokens = usage != null ? ((Number) usage.get("total_tokens")).intValue() : 0;

        return LlmResponse.builder()
                .content(content)
                .modelUsed(model)
                .tokensUsed(tokens)
                .durationMs(durationMs)
                .build();
    }

    @Override
    public String getProvider() {
        return PROVIDER;
    }
}
