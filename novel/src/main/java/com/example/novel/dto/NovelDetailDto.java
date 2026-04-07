package com.example.novel.dto;

import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.NovelStatus;

import java.time.Instant;
import java.util.List;

public record NovelDetailDto(
        Long id,
        String title,
        String authorName,
        Long authorId,
        Long categoryId,
        String categoryName,
        String coverUrl,
        String intro,
        NovelStatus status,
        ContentAuditStatus auditStatus,
        long wordCount,
        long visitCount,
        int recommendScore,
        Instant createdAt,
        Instant updatedAt,
        List<String> tagNames,
        List<ChapterItemDto> chapters
) {
}
