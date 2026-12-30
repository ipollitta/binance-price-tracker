package com.example.binance.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AveragePriceResponse(
        String symbol,
        BigDecimal averagePrice,
        OffsetDateTime from,
        OffsetDateTime to
) {
}