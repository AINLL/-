package com.example.novel.dto;

import java.time.Instant;

public record NewsDetailDto(
        Long id,
        String title,
        String summary,
        String content,
        Instant publishedAt
) {
}
