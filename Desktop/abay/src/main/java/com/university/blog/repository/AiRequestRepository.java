package com.university.blog.repository;

import com.university.blog.domain.AiRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AiRequestRepository extends JpaRepository<AiRequest, Long> {

    Page<AiRequest> findAllByUserIdOrderByRequestedAtDesc(Long userId, Pageable pageable);

    java.util.Optional<AiRequest> findByIdAndUserId(Long id, Long userId);
}
