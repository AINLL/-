package com.example.novel.dto;

import java.time.Instant;

public record BookshelfItemDto(
        Long id,
        Long novelId,
        String novelTitle,
        String coverUrl,
        Long lastChapterId,
        String lastChapterTitle,
        Instant lastReadAt,
        Instant savedAt
) {
}
