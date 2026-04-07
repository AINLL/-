package com.example.novel.dto;

import java.time.Instant;

public record ChapterItemDto(
        Long id,
        String title,
        int chapterIndex,
        boolean vip,
        int coinPrice,
        Instant publishAt
) {
}
