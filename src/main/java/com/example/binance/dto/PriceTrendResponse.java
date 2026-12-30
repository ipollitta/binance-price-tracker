package com.example.binance.dto;

import java.time.LocalDate;

public record PriceTrendResponse(
        String symbol,
        LocalDate start_date,
        LocalDate end_date,
        String trend
) {
}
