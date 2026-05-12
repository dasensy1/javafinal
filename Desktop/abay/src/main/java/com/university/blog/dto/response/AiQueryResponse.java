package com.university.blog.dto.response;

import com.university.blog.domain.AiRequest;

import java.time.LocalDateTime;

public record AiQueryResponse(
        Long id,
        String prompt,
        String response,
        String modelUsed,
        Integer tokensUsed,
        boolean cached,
        long durationMs,
        LocalDateTime requestedAt
) {
    public static AiQueryResponse from(AiRequest req) {
        return new AiQueryResponse(
                req.getId(),
                req.getPrompt(),
                req.getResponse(),
                req.getModelUsed(),
                req.getTokensUsed(),
                req.isCached(),
                req.getDurationMs() != null ? req.getDurationMs() : 0,
                req.getRequestedAt()
        );
    }
}
