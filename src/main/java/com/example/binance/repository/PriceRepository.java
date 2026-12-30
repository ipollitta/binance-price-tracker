package com.example.binance.repository;

import com.example.binance.entity.Price;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;

public interface PriceRepository extends JpaRepository<Price, Long> {

    Optional<Price> findTopByOrderByFetchedAtDesc();

    @Query(value = """
        SELECT AVG(price)
        FROM prices
        WHERE fetched_at >= :from
        AND fetched_at <= :to
        """, nativeQuery = true)
    Optional<BigDecimal> findAveragePriceBetween(
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to
    );

    Page<Price> findByFetchedAtBetween(
            OffsetDateTime from,
            OffsetDateTime to,
            Pageable pageable
    );

    Optional<Price> findFirstByFetchedAtBetweenOrderByFetchedAtAsc(
            OffsetDateTime from,
            OffsetDateTime to
    );

    Optional<Price> findFirstByFetchedAtBetweenOrderByFetchedAtDesc(
            OffsetDateTime from,
            OffsetDateTime to
    );

}


