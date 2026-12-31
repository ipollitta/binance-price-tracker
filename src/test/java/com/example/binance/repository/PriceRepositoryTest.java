package com.example.binance.repository;

import com.example.binance.entity.Price;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class PriceRepositoryTest {

    @Autowired
    private PriceRepository priceRepository;

    @Test
    void savePrice_shouldSavePriceToDatabase() {
        //given
        Price price = new Price(
                "BNBUSDT",
                new BigDecimal("850.50"),
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        //when
        Price savedPrice = priceRepository.save(price);

        //then
        assertThat(savedPrice.getId()).isNotNull();

        assertThat(savedPrice.getSymbol()).isEqualTo("BNBUSDT");
        assertThat(savedPrice.getPrice())
                .isEqualByComparingTo("850.50");
    }
}