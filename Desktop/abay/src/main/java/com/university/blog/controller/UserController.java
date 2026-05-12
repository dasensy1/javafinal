package com.university.blog.controller;

import com.university.blog.dto.response.UserResponse;
import com.university.blog.security.BlogUserPrincipal;
import com.university.blog.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "Users", description = "User profile and GDPR endpoints")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public UserResponse me(@AuthenticationPrincipal BlogUserPrincipal principal) {
        return userService.getProfile(principal.getUserId());
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete account (GDPR soft delete + anonymization)")
    public void deleteMe(@AuthenticationPrincipal BlogUserPrincipal principal) {
        userService.softDelete(principal.getUserId());
    }

    @GetMapping("/me/data-export")
    @Operation(summary = "Export all user data (GDPR)")
    public UserResponse exportData(@AuthenticationPrincipal BlogUserPrincipal principal) {
        return userService.getProfile(principal.getUserId());
    }
}
