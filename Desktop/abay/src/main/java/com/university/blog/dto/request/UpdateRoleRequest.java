package com.university.blog.dto.request;

import com.university.blog.domain.User;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(@NotNull User.Role role) {}
