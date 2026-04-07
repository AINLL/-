package com.example.novel.dto;

import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.NovelStatus;

import java.util.List;

public record NovelSummaryDto(
        Long id,
        String title,
        String authorName,
        Long categoryId,
        String categoryName,
        String coverUrl,
        String intro,
        NovelStatus status,
        ContentAuditStatus auditStatus,
        long wordCount,
        long visitCount,
        int recommendScore,
        List<String> tagNames
) {
}
