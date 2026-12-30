package com.example.binance.dto;

public record BinanceAvgPriceResponse(
        int mins,
        String price,
        long closeTime
) {
}
