package com.university.blog.controller;

import com.university.blog.dto.request.AiQueryRequest;
import com.university.blog.dto.response.AiQueryResponse;
import com.university.blog.security.BlogUserPrincipal;
import com.university.blog.service.AiQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "AI Queries", description = "LLM-powered AI query endpoints")
public class AiController {

    private final AiQueryService aiQueryService;

    @PostMapping("/query")
    @Operation(summary = "Submit AI query (summary, tags, custom)", responses = {
            @ApiResponse(responseCode = "200", description = "Query executed"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded"),
            @ApiResponse(responseCode = "502", description = "LLM service unavailable")
    })
    public AiQueryResponse query(@Valid @RequestBody AiQueryRequest request,
                                  @AuthenticationPrincipal BlogUserPrincipal principal) {
        return aiQueryService.query(principal.getUserId(), request);
    }

    @GetMapping("/history")
    @Operation(summary = "Get AI query history (paginated)")
    public Page<AiQueryResponse> history(@PageableDefault(size = 10) Pageable pageable,
                                          @AuthenticationPrincipal BlogUserPrincipal principal) {
        return aiQueryService.getHistory(principal.getUserId(), pageable);
    }

    @GetMapping("/history/{id}")
    @Operation(summary = "Get specific AI query by ID", responses = {
            @ApiResponse(responseCode = "200", description = "Found"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    public AiQueryResponse historyItem(@PathVariable Long id,
                                        @AuthenticationPrincipal BlogUserPrincipal principal) {
        return aiQueryService.getHistoryItem(principal.getUserId(), id);
    }
}
