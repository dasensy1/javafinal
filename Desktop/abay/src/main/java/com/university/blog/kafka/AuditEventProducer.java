package com.university.blog.kafka;

import com.university.blog.kafka.message.AuditEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.audit-events}")
    private String auditTopic;

    public void send(Long userId, String action, String entityType, Long entityId, String details) {
        AuditEvent event = AuditEvent.builder()
                .userId(userId)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();

        kafkaTemplate.send(auditTopic, String.valueOf(userId), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to send audit event action={} userId={}: {}", action, userId, ex.getMessage());
                    }
                });
    }
}
