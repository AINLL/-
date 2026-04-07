package com.example.novel.dto;

import com.example.novel.domain.Role;

import java.math.BigDecimal;

public record UserProfileDto(
        Long id,
        String username,
        String email,
        String nickname,
        Integer sex,
        String photoUrl,
        Role role,
        BigDecimal coinBalance,
        /** 作家笔名，非作家为 null */
        String penName,
        /** PENDING / ACTIVE 等，非申请作家为 null */
        String authorProfileStatus
) {
}
