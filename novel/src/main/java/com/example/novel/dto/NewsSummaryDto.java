package com.example.novel.dto;

import java.time.Instant;

public record NewsSummaryDto(
        Long id,
        String title,
        String summary,
        Instant publishedAt
) {
}
