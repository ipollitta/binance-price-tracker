package com.example.binance.service;

import com.example.binance.client.BinanceClient;
import com.example.binance.dto.BinanceAvgPriceResponse;
import com.example.binance.entity.Price;
import com.example.binance.repository.PriceRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.example.binance.dto.PriceTrendResponse;

@Service
public class PriceService {

    private final PriceRepository priceRepository;
    private final BinanceClient binanceClient;

    public PriceService(
            PriceRepository priceRepository,
            BinanceClient binanceClient
    ) {
        this.priceRepository = priceRepository;
        this.binanceClient = binanceClient;
    }

    public Price fetchAndSavePrice(String symbol) {

        BinanceAvgPriceResponse response =
                binanceClient.getAveragePrice(symbol);

        BigDecimal price = new BigDecimal(response.price());

        OffsetDateTime fetchedAt =
                OffsetDateTime.now(ZoneOffset.UTC);

        Price newPrice = new Price(symbol, price, fetchedAt);

        return priceRepository.save(newPrice);
    }

    public Optional<Price> getLatestPrice() {
        return priceRepository.findTopByOrderByFetchedAtDesc();
    }

    public Optional<BigDecimal> getAveragePrice(
            OffsetDateTime from,
            OffsetDateTime to
    ) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Start date must be before end date"
            );
        }

        return priceRepository.findAveragePriceBetween(from, to)
                .map(BigDecimal::valueOf);
    }

    public Page<Price> getPriceHistory(
            OffsetDateTime from,
            OffsetDateTime to,
            Pageable pageable
    ) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Start date must be before end date"
            );
        }

        return priceRepository.findByFetchedAtBetween(
                from,
                to,
                pageable
        );
    }

    public Optional<PriceTrendResponse> getPriceTrend(
            OffsetDateTime from,
            OffsetDateTime to
    ) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Start date must be before end date"
            );
        }

        Optional<Price> firstPrice =
                priceRepository.findFirstByFetchedAtBetweenOrderByFetchedAtAsc(
                        from, to
                );

        Optional<Price> lastPrice =
                priceRepository.findFirstByFetchedAtBetweenOrderByFetchedAtDesc(
                        from, to
                );

        if (firstPrice.isEmpty() || lastPrice.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal first = firstPrice.get().getPrice();
        BigDecimal last = lastPrice.get().getPrice();

        BigDecimal change = last.subtract(first);

        String trend;

        if (change.compareTo(BigDecimal.ZERO) > 0) {
            trend = "UPWARD";
        } else if (change.compareTo(BigDecimal.ZERO) < 0) {
            trend = "DOWNWARD";
        } else {
            trend = "FLAT";
        }

        return Optional.of(new PriceTrendResponse(
                firstPrice.get().getSymbol(),
                first,
                last,
                change,
                trend,
                from,
                to
        ));
    }
}
