package com.example.binance.controller;

import com.example.binance.dto.PriceResponse;
import com.example.binance.entity.Price;
import com.example.binance.service.PriceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.OffsetDateTime;
import org.springframework.web.bind.annotation.RequestParam;
import com.example.binance.dto.AveragePriceResponse;

import com.example.binance.dto.PriceHistoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.example.binance.dto.PriceTrendResponse;
import com.example.binance.dto.PriceHistoryPageResponse;

@RestController
@RequestMapping("/api/v1/prices")
public class PriceController {

    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @GetMapping("/latest")
    public ResponseEntity<PriceResponse> getLatestPrice() {
        return priceService.getLatestPrice()
                .map(price -> ResponseEntity.ok(toResponse(price)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private PriceResponse toResponse(Price price) {
        return new PriceResponse(
                price.getSymbol(),
                price.getPrice(),
                price.getFetchedAt()
        );
    }

    @GetMapping("/average")
    public ResponseEntity<AveragePriceResponse> getAveragePrice(
            @RequestParam OffsetDateTime from,
            @RequestParam OffsetDateTime to
    ) {
        return priceService.getAveragePrice(from, to)
                .map(average -> ResponseEntity.ok(
                        new AveragePriceResponse(average)
                ))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }


    @GetMapping
    public ResponseEntity<PriceHistoryPageResponse> getPriceHistory(
            @RequestParam OffsetDateTime from,
            @RequestParam OffsetDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and 100"
            );
        }

        Page<PriceHistoryResponse> result = priceService.getPriceHistory(
                from,
                to,
                PageRequest.of(
                        page,
                        size,
                        Sort.by(Sort.Direction.DESC, "fetchedAt")
                )
        ).map(price -> new PriceHistoryResponse(
                price.getSymbol(),
                price.getPrice(),
                price.getFetchedAt()
        ));

        PriceHistoryPageResponse response = new PriceHistoryPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.hasNext()
        );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/trend")
    public ResponseEntity<PriceTrendResponse> getPriceTrend(
            @RequestParam OffsetDateTime from,
            @RequestParam OffsetDateTime to
    ) {
        return priceService.getPriceTrend(from, to)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

