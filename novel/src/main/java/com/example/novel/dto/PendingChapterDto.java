package com.example.novel.dto;

import com.example.novel.domain.ContentAuditStatus;

import java.time.Instant;

public record PendingChapterDto(
        Long id,
        Long novelId,
        String novelTitle,
        String title,
        int chapterIndex,
        ContentAuditStatus auditStatus,
        Instant publishAt
) {
}
