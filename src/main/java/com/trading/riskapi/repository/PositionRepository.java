package com.trading.riskapi.repository;

import com.trading.riskapi.model.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PositionRepository extends JpaRepository<Position, Long> {

    List<Position> findByStatus(Position.PositionStatus status);

    List<Position> findBySymbolAndStatus(String symbol, Position.PositionStatus status);

    List<Position> findByAssetType(Position.AssetType assetType);

    @Query("SELECT p FROM Position p WHERE p.status = 'OPEN' AND p.symbol = :symbol")
    List<Position> findOpenPositionsBySymbol(@Param("symbol") String symbol);

    @Query("SELECT SUM(p.notionalValue) FROM Position p WHERE p.status = 'OPEN'")
    java.math.BigDecimal getTotalNotionalExposure();

    @Query("SELECT SUM(p.unrealizedPnl) FROM Position p WHERE p.status = 'OPEN'")
    java.math.BigDecimal getTotalUnrealizedPnl();

    @Query("SELECT p.assetType, SUM(p.notionalValue) FROM Position p WHERE p.status = 'OPEN' GROUP BY p.assetType")
    List<Object[]> getExposureByAssetType();
}
