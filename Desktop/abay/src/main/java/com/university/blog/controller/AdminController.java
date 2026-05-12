package com.university.blog.controller;

import com.university.blog.dto.request.UpdateLlmConfigRequest;
import com.university.blog.dto.request.UpdateRoleRequest;
import com.university.blog.dto.response.UserResponse;
import com.university.blog.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
@Tag(name = "Admin", description = "Admin-only user management and configuration")
public class AdminController {

    private final UserService userService;
    private final RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/users")
    @Operation(summary = "List all active users (paginated)")
    public Page<UserResponse> listUsers(@PageableDefault(size = 10) Pageable pageable) {
        return userService.listUsers(pageable);
    }

    @PutMapping("/users/{id}/role")
    @Operation(summary = "Update user role")
    public UserResponse updateRole(@PathVariable Long id,
                                   @Valid @RequestBody UpdateRoleRequest request) {
        return userService.updateRole(id, request.role());
    }

    @PutMapping("/config/llm")
    @Operation(summary = "Update LLM configuration (stored in Redis)")
    public Map<String, String> updateLlmConfig(@Valid @RequestBody UpdateLlmConfigRequest request) {
        // Store config in Redis (API key excluded from response for security)
        Map<String, Object> config = Map.of(
                "provider", request.provider(),
                "model", request.model(),
                "temperature", request.temperature() != null ? request.temperature() : 0.7,
                "maxTokens", request.maxTokens() != null ? request.maxTokens() : 1000
        );
        redisTemplate.opsForValue().set("config:llm:current", config, Duration.ofDays(365));
        log.info("LLM config updated by admin: provider={} model={}", request.provider(), request.model());
        return Map.of("status", "updated", "provider", request.provider(), "model", request.model());
    }
}
