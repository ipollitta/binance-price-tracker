package com.example.binance.client;

import com.example.binance.dto.BinanceAvgPriceResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.example.binance.exception.BinanceApiException;
import org.springframework.web.client.RestClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component
public class BinanceClient {

    private static final Logger log =
            LoggerFactory.getLogger(BinanceClient.class);

    public static final String API_BINANCE_COM = "https://api.binance.com";
    private final RestClient restClient;

    public BinanceClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl(API_BINANCE_COM)
                .build();
    }

    public BinanceAvgPriceResponse getAveragePrice(String symbol) {
        try {
            log.info("Calling Binance client...");

            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v3/avgPrice")
                            .queryParam("symbol", symbol)
                            .build())
                    .retrieve()
                    .body(BinanceAvgPriceResponse.class);

        } catch (RestClientException exception) {
            throw new BinanceApiException(
                    "Failed to get average price from Binance",
                    exception
            );
        }
    }
}
