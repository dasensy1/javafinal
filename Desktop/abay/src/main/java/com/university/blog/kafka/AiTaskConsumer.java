package com.university.blog.kafka;

import com.university.blog.adapter.llm.LlmAdapter;
import com.university.blog.adapter.llm.LlmAdapterFactory;
import com.university.blog.adapter.llm.LlmConfig;
import com.university.blog.adapter.llm.LlmResponse;
import com.university.blog.domain.Post;
import com.university.blog.kafka.message.AiTaskMessage;
import com.university.blog.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class AiTaskConsumer {

    private final PostRepository postRepository;
    private final LlmAdapterFactory llmAdapterFactory;

    @Value("${app.llm.default-provider}")
    private String defaultProvider;

    @Value("${app.llm.openai.api-key:}")
    private String openAiApiKey;

    @Value("${app.llm.openai.default-model}")
    private String defaultModel;

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 2000, multiplier = 2),
            dltTopicSuffix = ".DLT"
    )
    @KafkaListener(topics = "${app.kafka.topics.ai-tasks}",
                   groupId = "blog-ai-task-consumer",
                   containerFactory = "kafkaListenerContainerFactory")
    public void consume(@Payload AiTaskMessage message, Acknowledgment ack) {
        try {
            log.info("Processing AI task: type={} postId={} correlationId={}",
                    message.getType(), message.getPostId(), message.getCorrelationId());

            if ("auto_tags".equals(message.getType())) {
                processAutoTags(message.getPostId());
            }

            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to process AI task correlationId={}: {}", message.getCorrelationId(), e.getMessage());
            throw e;
        }
    }

    private void processAutoTags(Long postId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isEmpty()) {
            log.warn("Post not found for auto_tags: postId={}", postId);
            return;
        }

        Post post = postOpt.get();
        String prompt = String.format(
                "Generate 3-5 relevant tags for this blog post. Return only comma-separated tags, no explanation.\n\nTitle: %s\n\nContent: %s",
                post.getTitle(), post.getBody().substring(0, Math.min(post.getBody().length(), 500)));

        try {
            LlmConfig config = LlmConfig.builder()
                    .provider(defaultProvider)
                    .model(defaultModel)
                    .temperature(0.3)
                    .maxTokens(100)
                    .apiKey(openAiApiKey)
                    .build();

            LlmAdapter adapter = llmAdapterFactory.getAdapter(defaultProvider);
            LlmResponse response = adapter.query(prompt, config);

            List<String> existingTags = post.getTags();
            List<String> tags = Arrays.stream(response.getContent().split(","))
                    .map(String::trim)
                    .filter(t -> !t.isBlank() && !existingTags.contains(t))
                    .limit(5)
                    .toList();

            post.getTags().addAll(tags);
            postRepository.save(post);
            log.info("Auto-tagged postId={} with {} tags", postId, tags.size());
        } catch (Exception e) {
            log.error("Auto-tagging failed for postId={}: {}", postId, e.getMessage());
            // Don't rethrow — tagging failure is non-critical
        }
    }
}
