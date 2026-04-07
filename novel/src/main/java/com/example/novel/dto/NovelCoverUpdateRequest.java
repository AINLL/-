package com.example.novel.dto;

import jakarta.validation.constraints.Size;

/**
 * 作家更新作品封面（外链图片 URL；可空字符串表示清除封面）。
 */
public record NovelCoverUpdateRequest(
        @Size(max = 512) String coverUrl
) {
}
