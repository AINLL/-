package com.example.novel.web;

import com.example.novel.dto.BookshelfItemDto;
import com.example.novel.security.UserPrincipal;
import com.example.novel.service.BookshelfService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/me/bookshelf")
public class BookshelfController {

    private final BookshelfService bookshelfService;

    public BookshelfController(BookshelfService bookshelfService) {
        this.bookshelfService = bookshelfService;
    }

    @GetMapping
    public ApiResponse<List<BookshelfItemDto>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success(bookshelfService.list(principal.id()));
    }

    @PostMapping("/{novelId}")
    public ApiResponse<Void> add(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable long novelId
    ) {
        bookshelfService.add(principal.id(), novelId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{novelId}")
    public ApiResponse<Void> remove(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable long novelId
    ) {
        bookshelfService.remove(principal.id(), novelId);
        return ApiResponse.success();
    }

    @PostMapping("/{novelId}/progress/{chapterId}")
    public ApiResponse<Void> progress(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable long novelId,
            @PathVariable long chapterId
    ) {
        bookshelfService.recordProgress(principal.id(), novelId, chapterId);
        return ApiResponse.success();
    }
}
