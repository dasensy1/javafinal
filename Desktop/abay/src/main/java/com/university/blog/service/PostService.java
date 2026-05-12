package com.university.blog.service;

import com.university.blog.domain.Post;
import com.university.blog.domain.User;
import com.university.blog.dto.request.CreatePostRequest;
import com.university.blog.dto.request.UpdatePostRequest;
import com.university.blog.dto.response.PostResponse;
import com.university.blog.exception.ForbiddenException;
import com.university.blog.exception.ResourceNotFoundException;
import com.university.blog.kafka.AiTaskProducer;
import com.university.blog.kafka.AuditEventProducer;
import com.university.blog.repository.PostRepository;
import com.university.blog.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final AiTaskProducer aiTaskProducer;
    private final AuditEventProducer auditEventProducer;

    @Transactional(readOnly = true)
    public Page<PostResponse> getPublishedPosts(Pageable pageable) {
        return postRepository.findAllByStatus(Post.Status.PUBLISHED, pageable)
                .map(PostResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> getUserPosts(Long userId, Pageable pageable) {
        return postRepository.findAllByAuthorId(userId, pageable)
                .map(PostResponse::from);
    }

    @Transactional(readOnly = true)
    public PostResponse getPost(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id));
        return PostResponse.from(post);
    }

    @Transactional
    public PostResponse createPost(Long authorId, CreatePostRequest request) {
        User author = userRepository.findByIdAndDeletedAtIsNull(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        Post post = Post.builder()
                .title(request.title())
                .body(request.body())
                .tags(request.tags() != null ? new ArrayList<>(request.tags()) : new ArrayList<>())
                .category(request.category())
                .status(request.status() != null ? request.status() : Post.Status.DRAFT)
                .author(author)
                .build();

        Post saved = postRepository.save(post);
        auditEventProducer.send(authorId, "POST_CREATED", "Post", saved.getId(), null);

        if (request.autoTags()) {
            aiTaskProducer.sendAutoTagsTask(saved.getId(), authorId);
        }

        return PostResponse.from(saved);
    }

    @Transactional
    public PostResponse updatePost(Long postId, Long requesterId, String requesterRole, UpdatePostRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", postId));

        boolean isAuthor = post.getAuthor().getId().equals(requesterId);
        boolean isAdmin = "ADMIN".equals(requesterRole);

        if (!isAuthor && !isAdmin) {
            throw new ForbiddenException("You don't have permission to update this post");
        }

        if (request.title() != null) post.setTitle(request.title());
        if (request.body() != null) post.setBody(request.body());
        if (request.tags() != null) post.setTags(new ArrayList<>(request.tags()));
        if (request.category() != null) post.setCategory(request.category());
        if (request.status() != null) post.setStatus(request.status());

        Post updated = postRepository.save(post);
        auditEventProducer.send(requesterId, "POST_UPDATED", "Post", postId, null);
        return PostResponse.from(updated);
    }

    @Transactional
    public void deletePost(Long postId, Long requesterId, String requesterRole) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", postId));

        boolean isAuthor = post.getAuthor().getId().equals(requesterId);
        boolean isAdmin = "ADMIN".equals(requesterRole);

        if (!isAuthor && !isAdmin) {
            throw new ForbiddenException("You don't have permission to delete this post");
        }

        postRepository.delete(post);
        auditEventProducer.send(requesterId, "POST_DELETED", "Post", postId, null);
    }
}
