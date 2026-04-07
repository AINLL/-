package com.example.novel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RechargeRequest(
        @NotNull @DecimalMin("1") BigDecimal amountCoins
) {
}
