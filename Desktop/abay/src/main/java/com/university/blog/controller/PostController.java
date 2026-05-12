package com.university.blog.controller;

import com.university.blog.dto.request.CreatePostRequest;
import com.university.blog.dto.request.UpdatePostRequest;
import com.university.blog.dto.response.PostResponse;
import com.university.blog.security.BlogUserPrincipal;
import com.university.blog.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
@Tag(name = "Posts", description = "Blog post CRUD operations")
public class PostController {

    private final PostService postService;

    @GetMapping
    @Operation(summary = "List published posts (paginated)")
    public Page<PostResponse> list(@PageableDefault(size = 10) Pageable pageable) {
        return postService.getPublishedPosts(pageable);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "List posts by a specific user")
    public Page<PostResponse> listByUser(@PathVariable Long userId, @PageableDefault(size = 10) Pageable pageable) {
        return postService.getUserPosts(userId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get post by ID", responses = {
            @ApiResponse(responseCode = "200", description = "Post found"),
            @ApiResponse(responseCode = "404", description = "Post not found")
    })
    public PostResponse get(@PathVariable Long id) {
        return postService.getPost(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('EDITOR', 'ADMIN')")
    @Operation(summary = "Create new post (EDITOR, ADMIN)", responses = {
            @ApiResponse(responseCode = "201", description = "Post created"),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public PostResponse create(@Valid @RequestBody CreatePostRequest request,
                               @AuthenticationPrincipal BlogUserPrincipal principal) {
        return postService.createPost(principal.getUserId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update post (author or ADMIN)")
    public PostResponse update(@PathVariable Long id,
                               @Valid @RequestBody UpdatePostRequest request,
                               @AuthenticationPrincipal BlogUserPrincipal principal) {
        return postService.updatePost(id, principal.getUserId(), principal.getRole(), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Delete post (author or ADMIN)")
    public void delete(@PathVariable Long id,
                       @AuthenticationPrincipal BlogUserPrincipal principal) {
        postService.deletePost(id, principal.getUserId(), principal.getRole());
    }
}
