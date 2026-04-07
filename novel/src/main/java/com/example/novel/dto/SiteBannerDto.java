package com.example.novel.dto;

import jakarta.validation.constraints.NotBlank;

public record SiteBannerDto(
        Long id,
        @NotBlank String imageUrl,
        String linkUrl,
        String title,
        int sortOrder,
        boolean enabled
) {
}
