package com.example.binance.client;

import com.example.binance.dto.BinanceAvgPriceResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.example.binance.exception.BinanceApiException;
import org.springframework.web.client.RestClientException;


@Component
public class BinanceClient {

    private final RestClient restClient;

    public BinanceClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder
                .baseUrl("https://api.binance.com")
                .build();
    }

    public BinanceAvgPriceResponse getAveragePrice(String symbol) {
        try {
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
