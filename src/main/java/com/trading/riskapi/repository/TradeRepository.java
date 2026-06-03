package com.trading.riskapi.repository;

import com.trading.riskapi.model.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TradeRepository extends JpaRepository<Trade, Long> {

    Optional<Trade> findByTradeRef(String tradeRef);

    List<Trade> findBySymbol(String symbol);

    List<Trade> findByStatus(Trade.TradeStatus status);

    List<Trade> findByTradeDateBetween(LocalDateTime from, LocalDateTime to);

    @Query("SELECT t FROM Trade t WHERE t.symbol = :symbol AND t.tradeDate BETWEEN :from AND :to")
    List<Trade> findBySymbolAndDateRange(
            @Param("symbol") String symbol,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to);

    @Query("SELECT SUM(CASE WHEN t.side = 'LONG' THEN t.quantity * t.price ELSE 0 END) - " +
           "SUM(CASE WHEN t.side = 'SHORT' THEN t.quantity * t.price ELSE 0 END) " +
           "FROM Trade t WHERE t.status = 'SETTLED'")
    java.math.BigDecimal getRealizedPnl();

    @Query("SELECT COUNT(t) FROM Trade t WHERE t.status = 'PENDING'")
    long countPendingTrades();
}
