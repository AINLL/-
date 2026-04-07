package com.example.novel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record NovelCreateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull Long categoryId,
        String coverUrl,
        @Size(max = 4000) String intro,
        List<Long> tagIds
) {
}
