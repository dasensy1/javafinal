package com.university.blog.kafka;

import com.university.blog.kafka.message.AiTaskMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiTaskProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.ai-tasks}")
    private String aiTasksTopic;

    public void sendAutoTagsTask(Long postId, Long userId) {
        AiTaskMessage message = AiTaskMessage.builder()
                .postId(postId)
                .type("auto_tags")
                .userId(userId)
                .correlationId(UUID.randomUUID().toString())
                .createdAt(java.time.LocalDateTime.now())
                .build();

        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(aiTasksTopic, String.valueOf(postId), message);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send auto_tags task for postId={}: {}", postId, ex.getMessage());
            } else {
                log.debug("Sent auto_tags task for postId={} to partition={}",
                        postId, result.getRecordMetadata().partition());
            }
        });
    }
}
