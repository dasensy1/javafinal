package com.university.blog.service;

import com.university.blog.domain.User;
import com.university.blog.dto.response.UserResponse;
import com.university.blog.exception.ResourceNotFoundException;
import com.university.blog.kafka.AuditEventProducer;
import com.university.blog.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuditEventProducer auditEventProducer;

    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return UserResponse.from(user);
    }

    @Transactional
    public void softDelete(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        // GDPR: anonymize personal data
        String anonymizedEmail = "deleted_" + UUID.randomUUID() + "@anonymous.invalid";
        user.setEmail(anonymizedEmail);
        user.setPasswordHash(null);
        user.setOauthProvider(null);
        user.setOauthId(null);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

        auditEventProducer.send(userId, "USER_DELETED", "User", userId, "GDPR soft delete");
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> listUsers(Pageable pageable) {
        return userRepository.findAllActive(pageable).map(UserResponse::from);
    }

    @Transactional
    public UserResponse updateRole(Long userId, User.Role role) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        User.Role oldRole = user.getRole();
        user.setRole(role);
        user.setRequestLimit(switch (role) {
            case GUEST -> 5;
            case USER -> 50;
            case EDITOR -> 200;
            case ADMIN -> Integer.MAX_VALUE;
        });
        userRepository.save(user);
        auditEventProducer.send(userId, "ROLE_CHANGED", "User", userId,
                "from=" + oldRole + ",to=" + role);
        return UserResponse.from(user);
    }
}
