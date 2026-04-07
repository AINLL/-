package com.example.novel.dto;

public record AdminDashboardDto(
        long userCount,
        long novelCount,
        long chapterCount,
        long newsCount
) {
}
