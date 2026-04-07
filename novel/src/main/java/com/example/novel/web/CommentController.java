package com.example.novel.web;

import com.example.novel.dto.CommentCreateRequest;
import com.example.novel.dto.CommentThreadDto;
import com.example.novel.security.UserPrincipal;
import com.example.novel.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/novels/{novelId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public ApiResponse<List<CommentThreadDto>> list(@PathVariable long novelId) {
        return ApiResponse.success(commentService.listForNovel(novelId));
    }

    @PostMapping
    public ApiResponse<CommentThreadDto> add(
            @PathVariable long novelId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        return ApiResponse.success(commentService.add(novelId, principal.id(), request));
    }
}
