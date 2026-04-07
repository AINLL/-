package com.example.novel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record NovelTipRequest(
        @NotNull @DecimalMin("1") BigDecimal amountCoins,
        @Size(max = 200) String message
) {
}
