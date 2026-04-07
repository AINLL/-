package com.example.novel.web;

import com.example.novel.dto.AuthorStatsDto;
import com.example.novel.dto.ChapterCreateRequest;
import com.example.novel.dto.ChapterItemDto;
import com.example.novel.dto.ExtractedChapterDocumentDto;
import com.example.novel.dto.NovelCoverUpdateRequest;
import com.example.novel.dto.NovelCreateRequest;
import com.example.novel.dto.NovelDetailDto;
import com.example.novel.dto.NovelSummaryDto;
import com.example.novel.security.UserPrincipal;
import com.example.novel.service.AuthorDashboardService;
import com.example.novel.service.ChapterDocumentService;
import com.example.novel.service.ChapterService;
import com.example.novel.service.NovelService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/author")
@PreAuthorize("hasAnyRole('AUTHOR','ADMIN')")
public class AuthorController {

    private final NovelService novelService;
    private final ChapterService chapterService;
    private final AuthorDashboardService authorDashboardService;
    private final ChapterDocumentService chapterDocumentService;

    public AuthorController(
            NovelService novelService,
            ChapterService chapterService,
            AuthorDashboardService authorDashboardService,
            ChapterDocumentService chapterDocumentService
    ) {
        this.novelService = novelService;
        this.chapterService = chapterService;
        this.authorDashboardService = authorDashboardService;
        this.chapterDocumentService = chapterDocumentService;
    }

    @GetMapping("/novels")
    public ApiResponse<PageResponse<NovelSummaryDto>> myNovels(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.success(PageResponse.from(novelService.authorWorks(principal.id(), pageable)));
    }

    @GetMapping("/novels/{novelId}")
    public ApiResponse<NovelDetailDto> novelEditorView(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable long novelId
    ) {
        return ApiResponse.success(novelService.authorDetail(novelId, principal.id()));
    }

    @GetMapping("/stats")
    public ApiResponse<List<AuthorStatsDto>> stats(@AuthenticationPrincipal UserPrincipal principal) {
        return ApiResponse.success(authorDashboardService.statsForAuthor(principal.id()));
    }

    @PostMapping("/novels")
    public ApiResponse<NovelSummaryDto> createNovel(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody NovelCreateRequest request
    ) {
        return ApiResponse.success(novelService.createForAuthor(principal.id(), request));
    }

    @PostMapping("/novels/{novelId}/chapters")
    public ApiResponse<ChapterItemDto> addChapter(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable long novelId,
            @Valid @RequestBody ChapterCreateRequest request
    ) {
        return ApiResponse.success(chapterService.addChapter(principal.id(), novelId, request));
    }

    @PatchMapping("/novels/{novelId}/cover")
    public ApiResponse<NovelSummaryDto> updateNovelCover(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable long novelId,
            @Valid @RequestBody NovelCoverUpdateRequest request
    ) {
        return ApiResponse.success(novelService.updateCoverForAuthor(principal.id(), novelId, request));
    }

    /**
     * 从本地 .txt（UTF-8）或 .docx 提取正文，供作家粘贴确认后再提交 {@link #addChapter}。
     */
    @PostMapping(value = "/documents/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ExtractedChapterDocumentDto> extractDocument(
            @RequestPart("file") MultipartFile file
    ) {
        return ApiResponse.success(chapterDocumentService.extract(file));
    }
}
