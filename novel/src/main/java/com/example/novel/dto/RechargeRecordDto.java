package com.example.novel.dto;

import com.example.novel.domain.OrderStatus;
import com.example.novel.domain.OrderType;

import java.math.BigDecimal;
import java.time.Instant;

public record RechargeRecordDto(
        Long id,
        OrderType type,
        BigDecimal amountCoins,
        OrderStatus status,
        Instant createdAt,
        String remark
) {
}
