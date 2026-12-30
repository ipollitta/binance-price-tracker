package com.example.binance.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "prices")
public class Price {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false, precision = 30, scale = 12)
    private BigDecimal price;

    @Column(name = "fetched_at", nullable = false)
    private OffsetDateTime fetchedAt;

    protected Price() {
    }

    public Price(String symbol, BigDecimal price, OffsetDateTime fetchedAt) {
        this.symbol = symbol;
        this.price = price;
        this.fetchedAt = fetchedAt;
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public OffsetDateTime getFetchedAt() {
        return fetchedAt;
    }
}
