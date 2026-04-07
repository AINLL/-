package com.example.novel.dto;

import java.time.Instant;
import java.util.List;

public record CommentThreadDto(
        Long id,
        String userNickname,
        String content,
        Instant createdAt,
        List<CommentThreadDto> replies
) {
}
