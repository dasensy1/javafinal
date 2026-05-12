package com.university.blog.adapter.llm;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LlmConfig {
    private String provider;
    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String apiKey;
    private String baseUrl;
}
