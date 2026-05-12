package com.university.blog.kafka.message;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AiTaskMessage {
    private Long postId;
    private String type;      // auto_tags, summary
    private Long userId;
    private String correlationId;
    private LocalDateTime createdAt;
}
