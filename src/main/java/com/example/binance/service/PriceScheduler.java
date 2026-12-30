package com.example.binance.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PriceScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(PriceScheduler.class);

    private final PriceService priceService;
    private final String symbol;

    public PriceScheduler(
            PriceService priceService,
            @Value("${binance.symbol:BNBUSDT}") String symbol
    ) {
        this.priceService = priceService;
        this.symbol = symbol;
    }

    @Scheduled(fixedDelayString = "${BINANCE_POLL_INTERVAL:PT30S}")
    public void fetchPrice() {

        try {
            var savedPrice = priceService.fetchAndSavePrice(symbol);

            log.info(
                    "Price saved: symbol={}, price={}, fetchedAt={}",
                    savedPrice.getSymbol(),
                    savedPrice.getPrice(),
                    savedPrice.getFetchedAt()
            );

        } catch (Exception exception) {
            log.error(
                    "Failed to fetch price for symbol {}",
                    symbol,
                    exception
            );
        }
    }
}
