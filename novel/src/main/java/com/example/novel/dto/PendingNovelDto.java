package com.example.novel.dto;

import com.example.novel.domain.ContentAuditStatus;
import com.example.novel.domain.NovelStatus;

import java.time.Instant;

public record PendingNovelDto(
        Long id,
        String title,
        Long authorId,
        String authorName,
        NovelStatus status,
        ContentAuditStatus auditStatus,
        Instant createdAt
) {
}
