package com.example.binance.exception;

public class BinanceApiException extends RuntimeException {

    public BinanceApiException(String message, Throwable cause) {
        super(message, cause);
    }
}