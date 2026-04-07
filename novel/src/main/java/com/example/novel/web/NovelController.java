package com.example.novel.web;

import com.example.novel.domain.NovelStatus;
import com.example.novel.dto.NovelDetailDto;
import com.example.novel.dto.NovelSummaryDto;
import com.example.novel.dto.NovelTipRequest;
import com.example.novel.service.NovelService;
import com.example.novel.service.NovelTipService;
import com.example.novel.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/novels")
public class NovelController {

    private final NovelService novelService;
    private final NovelTipService novelTipService;

    public NovelController(NovelService novelService, NovelTipService novelTipService) {
        this.novelService = novelService;
        this.novelTipService = novelTipService;
    }

    @GetMapping("/search")
    public ApiResponse<PageResponse<NovelSummaryDto>> search(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long minWordCount,
            @RequestParam(required = false) Long maxWordCount,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) String novelStatus,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        NovelStatus st = parseNovelStatus(novelStatus);
        Page<NovelSummaryDto> page = novelService.search(
                categoryId, keyword, minWordCount, maxWordCount, tagId, st, pageable
        );
        return ApiResponse.success(PageResponse.from(page));
    }

    private static NovelStatus parseNovelStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return NovelStatus.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("novelStatus 须为 SERIALIZING 或 FINISHED");
        }
    }

    @GetMapping("/rank")
    public ApiResponse<PageResponse<NovelSummaryDto>> rank(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.success(PageResponse.from(novelService.ranking(pageable)));
    }

    @GetMapping("/recommend")
    public ApiResponse<PageResponse<NovelSummaryDto>> recommend(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.success(PageResponse.from(novelService.recommend(pageable)));
    }

    @GetMapping("/{id}")
    public ApiResponse<NovelDetailDto> detail(@PathVariable long id) {
        return ApiResponse.success(novelService.detail(id, true));
    }

    @PostMapping("/{id}/tips")
    public ApiResponse<Void> tip(
            @PathVariable long id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody NovelTipRequest request
    ) {
        novelTipService.tip(principal.id(), id, request);
        return ApiResponse.success();
    }
}
