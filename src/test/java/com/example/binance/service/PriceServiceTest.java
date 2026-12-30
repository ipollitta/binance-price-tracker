package com.example.binance.service;

import com.example.binance.client.BinanceClient;
import com.example.binance.dto.BinanceAvgPriceResponse;
import com.example.binance.entity.Price;
import com.example.binance.repository.PriceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.OffsetDateTime;
import java.util.Optional;
import com.example.binance.exception.BinanceApiException;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PriceServiceTest {

    @Mock
    private PriceRepository priceRepository;

    @Mock
    private BinanceClient binanceClient;

    @InjectMocks
    private PriceService priceService;

    @Test
    void fetchAndSavePrice_shouldSavePriceFromBinance() {

        // Arrange
        BinanceAvgPriceResponse response =
                new BinanceAvgPriceResponse(
                        5,
                        "460.50",
                        1767000000000L
                );

        when(binanceClient.getAveragePrice("BNBUSDT"))
                .thenReturn(response);

        when(priceRepository.save(any(Price.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Price result = priceService.fetchAndSavePrice("BNBUSDT");

        // Assert
        assertNotNull(result);
        assertEquals("BNBUSDT", result.getSymbol());
        assertEquals(
                0,
                new BigDecimal("460.50").compareTo(result.getPrice())
        );
        assertNotNull(result.getFetchedAt());
    }

    @Test
    void getAveragePrice_shouldReturnAveragePrice() {

        // Arrange
        OffsetDateTime from =
                OffsetDateTime.parse("2026-12-29T00:00:00Z");

        OffsetDateTime to =
                OffsetDateTime.parse("2026-12-30T23:59:59Z");

        when(priceRepository.findAveragePriceBetween(from, to))
                .thenReturn(Optional.of(new BigDecimal("460.5")));

        // Act
        Optional<BigDecimal> result =
                priceService.getAveragePrice(from, to);

        // Assert
        assertTrue(result.isPresent());

        assertEquals(
                0,
                new BigDecimal("460.50").compareTo(result.get())
        );
    }

    @Test
    void getPriceTrend_shouldReturnUpwardTrend() {

        // Arrange
        OffsetDateTime from =
                OffsetDateTime.parse("2026-12-29T00:00:00Z");

        OffsetDateTime to =
                OffsetDateTime.parse("2026-12-30T23:59:59Z");

        Price firstPrice = new Price(
                "BNBUSDT",
                new BigDecimal("450.00"),
                from
        );

        Price lastPrice = new Price(
                "BNBUSDT",
                new BigDecimal("460.00"),
                to
        );

        when(priceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtAsc(from, to))
                .thenReturn(Optional.of(firstPrice));

        when(priceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtDesc(from, to))
                .thenReturn(Optional.of(lastPrice));

        // Act
        var result = priceService.getPriceTrend(from, to);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("UPWARD", result.get().trend());

        assertEquals("BNBUSDT", result.get().symbol());
        assertEquals(from.toLocalDate(), result.get().start_date());
        assertEquals(to.toLocalDate(), result.get().end_date());
    }

    @Test
    void getPriceTrend_shouldReturnDownwardTrend() {

        OffsetDateTime from =
                OffsetDateTime.parse("2026-12-29T00:00:00Z");

        OffsetDateTime to =
                OffsetDateTime.parse("2026-12-30T23:59:59Z");

        Price firstPrice = new Price(
                "BNBUSDT",
                new BigDecimal("460.00"),
                from
        );

        Price lastPrice = new Price(
                "BNBUSDT",
                new BigDecimal("450.00"),
                to
        );

        when(priceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtAsc(from, to))
                .thenReturn(Optional.of(firstPrice));

        when(priceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtDesc(from, to))
                .thenReturn(Optional.of(lastPrice));

        var result = priceService.getPriceTrend(from, to);

        assertTrue(result.isPresent());
        assertEquals("DOWNWARD", result.get().trend());
        assertEquals("BNBUSDT", result.get().symbol());
        assertEquals(from.toLocalDate(), result.get().start_date());
        assertEquals(to.toLocalDate(), result.get().end_date());
    }

    @Test
    void getPriceTrend_shouldReturnEmptyWhenNoPricesExist() {

        OffsetDateTime from =
                OffsetDateTime.parse("2026-12-29T00:00:00Z");

        OffsetDateTime to =
                OffsetDateTime.parse("2026-12-30T23:59:59Z");

        when(priceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtAsc(from, to))
                .thenReturn(Optional.empty());

        when(priceRepository
                .findFirstByFetchedAtBetweenOrderByFetchedAtDesc(from, to))
                .thenReturn(Optional.empty());

        var result = priceService.getPriceTrend(from, to);

        assertTrue(result.isEmpty());
    }

    @Test
    void fetchAndSavePrice_shouldThrowExceptionWhenPriceIsEmpty() {

        BinanceAvgPriceResponse response =
                new BinanceAvgPriceResponse(
                        5,
                        "",
                        1767000000000L
                );

        when(binanceClient.getAveragePrice("BNBUSDT"))
                .thenReturn(response);

        assertThrows(
                BinanceApiException.class,
                () -> priceService.fetchAndSavePrice("BNBUSDT")
        );

        verify(priceRepository, never()).save(any(Price.class));
    }

    @Test
    void fetchAndSavePrice_shouldThrowExceptionWhenPriceIsInvalid() {

        BinanceAvgPriceResponse response =
                new BinanceAvgPriceResponse(
                        5,
                        "invalid",
                        1767000000000L
                );

        when(binanceClient.getAveragePrice("BNBUSDT"))
                .thenReturn(response);

        assertThrows(
                BinanceApiException.class,
                () -> priceService.fetchAndSavePrice("BNBUSDT")
        );

        verify(priceRepository, never()).save(any(Price.class));
    }
}