package com.university.blog.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateLlmConfigRequest(
        @NotBlank String provider,
        @NotBlank String model,
        Double temperature,
        Integer maxTokens,
        String apiKey
) {}
