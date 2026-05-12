package com.university.blog.dto.response;

import com.university.blog.domain.User;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        String role,
        String oauthProvider,
        Integer requestCount,
        Integer requestLimit,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                user.getOauthProvider(),
                user.getRequestCount(),
                user.getRequestLimit(),
                user.getCreatedAt()
        );
    }
}
