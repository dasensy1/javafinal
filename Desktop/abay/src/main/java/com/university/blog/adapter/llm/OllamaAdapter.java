package com.university.blog.adapter.llm;

import com.university.blog.exception.LlmException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.Map;

@Component
@Slf4j
public class OllamaAdapter implements LlmAdapter {

    private static final String PROVIDER = "ollama";

    private final WebClient webClient;
    private final String defaultBaseUrl;
    private final String defaultModel;
    private final Duration timeout;

    public OllamaAdapter(
            WebClient.Builder builder,
            @Value("${app.llm.ollama.base-url}") String defaultBaseUrl,
            @Value("${app.llm.ollama.default-model}") String defaultModel,
            @Value("${app.llm.ollama.timeout}") Duration timeout) {
        this.webClient = builder.build();
        this.defaultBaseUrl = defaultBaseUrl;
        this.defaultModel = defaultModel;
        this.timeout = timeout;
    }

    @Override
    public LlmResponse query(String prompt, LlmConfig config) {
        String baseUrl = config.getBaseUrl() != null ? config.getBaseUrl() : defaultBaseUrl;
        String model = config.getModel() != null ? config.getModel() : defaultModel;

        long start = System.currentTimeMillis();

        try {
            Map<?, ?> responseBody = webClient.post()
                    .uri(baseUrl + "/api/generate")
                    .header("Content-Type", "application/json")
                    .bodyValue(Map.of(
                            "model", model,
                            "prompt", prompt,
                            "stream", false,
                            "options", Map.of(
                                    "temperature", config.getTemperature() != null ? config.getTemperature() : 0.7,
                                    "num_predict", config.getMaxTokens() != null ? config.getMaxTokens() : 1000
                            )
                    ))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(timeout)
                    .block();

            return parseResponse(responseBody, model, System.currentTimeMillis() - start);
        } catch (WebClientResponseException e) {
            log.error("Ollama API error: status={}", e.getStatusCode());
            throw new LlmException("Ollama returned error: " + e.getStatusCode(), e);
        } catch (Exception e) {
            log.error("Ollama request failed", e);
            throw new LlmException("Failed to call Ollama", e);
        }
    }

    private LlmResponse parseResponse(Map<?, ?> body, String model, long durationMs) {
        if (body == null) throw new LlmException("Empty response from Ollama");

        String content = (String) body.get("response");
        if (content == null) throw new LlmException("No response in Ollama output");

        Object evalCount = body.get("eval_count");
        int tokens = evalCount instanceof Number ? ((Number) evalCount).intValue() : 0;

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
