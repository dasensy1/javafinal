package com.university.blog.dto.request;

import com.university.blog.domain.Post;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePostRequest(
        @NotBlank @Size(max = 500) String title,
        @NotBlank String body,
        List<String> tags,
        String category,
        Post.Status status,
        boolean autoTags
) {}
