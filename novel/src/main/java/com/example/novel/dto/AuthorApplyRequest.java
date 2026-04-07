package com.example.novel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorApplyRequest(
        @NotBlank @Size(min = 2, max = 64) String penName
) {
}
