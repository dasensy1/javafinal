package com.university.blog.dto.response;

import com.university.blog.domain.Post;

import java.time.LocalDateTime;
import java.util.List;

public record PostResponse(
        Long id,
        String title,
        String body,
        List<String> tags,
        String category,
        String status,
        Long authorId,
        String authorEmail,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getBody(),
                post.getTags(),
                post.getCategory(),
                post.getStatus().name(),
                post.getAuthor().getId(),
                post.getAuthor().getEmail(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
