package com.example.novel.dto;

import java.time.Instant;

public record CommentViewDto(
        Long id,
        String userNickname,
        String content,
        Instant createdAt
) {
}
