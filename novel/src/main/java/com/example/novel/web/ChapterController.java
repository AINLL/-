package com.example.novel.web;

import com.example.novel.domain.Role;
import com.example.novel.dto.ChapterReadDto;
import com.example.novel.security.UserPrincipal;
import com.example.novel.service.BookshelfService;
import com.example.novel.service.ChapterService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/novels/{novelId}/chapters")
public class ChapterController {

    private final ChapterService chapterService;
    private final BookshelfService bookshelfService;

    public ChapterController(ChapterService chapterService, BookshelfService bookshelfService) {
        this.chapterService = chapterService;
        this.bookshelfService = bookshelfService;
    }

    @GetMapping("/{chapterId}")
    public ApiResponse<ChapterReadDto> read(
            @PathVariable long novelId,
            @PathVariable long chapterId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Long uid = principal != null ? principal.id() : null;
        Role role = principal != null ? principal.role() : null;
        ChapterReadDto dto = chapterService.read(novelId, chapterId, uid, role);
        if (principal != null) {
            bookshelfService.recordProgress(principal.id(), novelId, chapterId);
        }
        return ApiResponse.success(dto);
    }
}
