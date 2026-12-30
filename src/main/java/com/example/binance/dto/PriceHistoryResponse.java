package com.example.binance.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PriceHistoryResponse(
        String symbol,
        BigDecimal price,
        OffsetDateTime fetchedAt
) {
}