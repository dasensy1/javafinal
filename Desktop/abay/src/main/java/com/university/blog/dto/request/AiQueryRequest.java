package com.university.blog.dto.request;

import jakarta.validation.constraints.NotNull;

public record AiQueryRequest(
        String prompt,
        Long postId,
        @NotNull QueryType type
) {
    public enum QueryType {
        SUMMARY, TAGS, CUSTOM
    }
}
