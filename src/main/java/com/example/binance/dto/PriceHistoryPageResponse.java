
package com.example.binance.dto;

import java.util.List;

public record PriceHistoryPageResponse(
        List<PriceHistoryResponse> items,
        int page,
        int size,
        long totalElements,
        boolean hasNext
) {
}
