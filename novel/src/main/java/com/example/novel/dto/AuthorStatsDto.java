package com.example.novel.dto;

import java.math.BigDecimal;

public record AuthorStatsDto(
        Long novelId,
        String novelTitle,
        long tipCount,
        BigDecimal tipTotalCoins,
        long bookshelfCount
) {
}
