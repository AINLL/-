package com.example.novel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChapterCreateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull Integer chapterIndex,
        @Size(max = 1_000_000) String content,
        boolean vip,
        int coinPrice
) {
}
