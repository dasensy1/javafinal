package com.university.blog.kafka;

import com.university.blog.domain.AuditLog;
import com.university.blog.kafka.message.AuditEvent;
import com.university.blog.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventConsumer {

    private final AuditLogRepository auditLogRepository;

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 1000, multiplier = 2),
            dltTopicSuffix = ".DLT"
    )
    @KafkaListener(topics = "${app.kafka.topics.audit-events}",
                   groupId = "blog-audit-consumer",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consume(@Payload AuditEvent event, Acknowledgment ack) {
        try {
            AuditLog log = AuditLog.builder()
                    .userId(event.getUserId())
                    .action(event.getAction())
                    .entityType(event.getEntityType())
                    .entityId(event.getEntityId())
                    .details(event.getDetails())
                    .timestamp(event.getTimestamp())
                    .build();
            auditLogRepository.save(log);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to persist audit event: {}", e.getMessage());
            throw e;
        }
    }
}
