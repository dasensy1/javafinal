package com.university.blog.adapter.llm;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LlmResponse {
    private String content;
    private String modelUsed;
    private int tokensUsed;
    private long durationMs;
}
