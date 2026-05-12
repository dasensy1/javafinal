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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock PostRepository postRepository;
    @Mock UserRepository userRepository;
    @Mock AiTaskProducer aiTaskProducer;
    @Mock AuditEventProducer auditEventProducer;

    @InjectMocks PostService postService;

    private User buildUser(Long id, User.Role role) {
        return User.builder().id(id).email("user" + id + "@example.com").role(role).build();
    }

    private Post buildPost(Long id, User author) {
        Post post = Post.builder()
                .title("Test Post")
                .body("Content here")
                .tags(new ArrayList<>())
                .status(Post.Status.PUBLISHED)
                .author(author)
                .build();
        ReflectionTestUtils.setField(post, "id", id);
        return post;
    }

    @Test
    void createPost_savesPostAndSendsAudit() {
        User author = buildUser(1L, User.Role.EDITOR);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(author));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> {
            Post p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 10L);
            return p;
        });

        PostResponse result = postService.createPost(1L,
                new CreatePostRequest("Title", "Body", List.of("java"), "Tech", Post.Status.DRAFT, false));

        assertThat(result.title()).isEqualTo("Title");
        verify(postRepository).save(any(Post.class));
        verify(auditEventProducer).send(eq(1L), eq("POST_CREATED"), eq("Post"), eq(10L), any());
        verify(aiTaskProducer, never()).sendAutoTagsTask(any(), any());
    }

    @Test
    void createPost_triggersAutoTags_whenFlagTrue() {
        User author = buildUser(1L, User.Role.EDITOR);
        when(userRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(author));
        when(postRepository.save(any(Post.class))).thenAnswer(inv -> {
            Post p = inv.getArgument(0);
            ReflectionTestUtils.setField(p, "id", 10L);
            return p;
        });

        postService.createPost(1L, new CreatePostRequest("Title", "Body", null, null, Post.Status.DRAFT, true));

        verify(aiTaskProducer).sendAutoTagsTask(10L, 1L);
    }

    @Test
    void updatePost_throwsForbidden_whenNotAuthorAndNotAdmin() {
        User author = buildUser(1L, User.Role.EDITOR);
        Post post = buildPost(1L, author);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> postService.updatePost(1L, 2L, "USER",
                new UpdatePostRequest("New", null, null, null, null)))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void updatePost_allowsAdmin_toUpdateAnyPost() {
        User author = buildUser(1L, User.Role.EDITOR);
        Post post = buildPost(1L, author);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(postRepository.save(any(Post.class))).thenReturn(post);

        PostResponse result = postService.updatePost(1L, 99L, "ADMIN",
                new UpdatePostRequest("Updated", null, null, null, Post.Status.PUBLISHED));

        assertThat(result).isNotNull();
    }

    @Test
    void deletePost_throwsNotFound_whenPostDoesNotExist() {
        when(postRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> postService.deletePost(999L, 1L, "ADMIN"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deletePost_throwsForbidden_whenNotAuthor() {
        User author = buildUser(1L, User.Role.EDITOR);
        Post post = buildPost(1L, author);
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        assertThatThrownBy(() -> postService.deletePost(1L, 2L, "USER"))
                .isInstanceOf(ForbiddenException.class);
    }
}
