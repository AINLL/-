package com.example.novel.dto;

import com.example.novel.domain.AuthorProfileStatus;

import java.time.Instant;

public record PendingAuthorDto(
        Long profileId,
        Long userId,
        String username,
        String penName,
        AuthorProfileStatus status,
        Instant createdAt
) {
}
