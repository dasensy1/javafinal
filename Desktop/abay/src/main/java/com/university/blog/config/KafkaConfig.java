package com.university.blog.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topics.ai-tasks}")
    private String aiTasksTopic;

    @Value("${app.kafka.topics.ai-tasks-dlq}")
    private String aiTasksDlqTopic;

    @Value("${app.kafka.topics.audit-events}")
    private String auditEventsTopic;

    @Value("${app.kafka.topics.audit-events-dlq}")
    private String auditEventsDlqTopic;

    @Bean
    public NewTopic aiTasksTopic() {
        return TopicBuilder.name(aiTasksTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic aiTasksDlqTopic() {
        return TopicBuilder.name(aiTasksDlqTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic auditEventsTopic() {
        return TopicBuilder.name(auditEventsTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic auditEventsDlqTopic() {
        return TopicBuilder.name(auditEventsDlqTopic)
                .partitions(1)
                .replicas(1)
                .build();
    }
}
