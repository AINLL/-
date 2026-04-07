package com.example.novel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @Size(max = 64) String nickname,
        @Email(message = "邮箱格式不正确") String email,
        Integer sex,
        @Size(max = 512) String photoUrl
) {
}
