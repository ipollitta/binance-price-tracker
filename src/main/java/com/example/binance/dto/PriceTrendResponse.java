package com.example.binance.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PriceTrendResponse(
        String symbol,
        BigDecimal firstPrice,
        BigDecimal lastPrice,
        BigDecimal change,
        String trend,
        OffsetDateTime from,
        OffsetDateTime to
) {
}