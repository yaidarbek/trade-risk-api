package com.trading.riskapi.service;

import com.trading.riskapi.dto.RiskReport;
import com.trading.riskapi.model.Position;
import com.trading.riskapi.repository.PositionRepository;
import com.trading.riskapi.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RiskService {

    private final PositionRepository positionRepository;
    private final TradeRepository tradeRepository;
    private final PricingService pricingService;

    @Value("${app.risk.var-confidence:0.95}")
    private double varConfidence;

    @Value("${app.risk.var-horizon-days:10}")
    private int varHorizonDays;

    @Value("${app.risk.margin-initial-pct:0.15}")
    private double marginInitialPct;

    @Value("${app.risk.margin-maintenance-pct:0.10}")
    private double marginMaintenancePct;

    public RiskReport generateFullReport() {
        return RiskReport.builder()
                .pnl(calculatePnl())
                .exposure(calculateExposure())
                .valueAtRisk(calculateVar())
                .portfolioGreeks(calculatePortfolioGreeks())
                .margin(calculateMargin())
                .build();
    }

    public RiskReport.PnlSummary calculatePnl() {
        BigDecimal unrealizedPnl = positionRepository.getTotalUnrealizedPnl();
        BigDecimal realizedPnl = tradeRepository.getRealizedPnl();

        if (unrealizedPnl == null) unrealizedPnl = BigDecimal.ZERO;
        if (realizedPnl == null) realizedPnl = BigDecimal.ZERO;

        List<Position> openPositions = positionRepository.findByStatus(Position.PositionStatus.OPEN);
        List<Position> closedPositions = positionRepository.findByStatus(Position.PositionStatus.CLOSED);

        return RiskReport.PnlSummary.builder()
                .realizedPnl(realizedPnl)
                .unrealizedPnl(unrealizedPnl)
                .totalPnl(realizedPnl.add(unrealizedPnl))
                .openPositions(openPositions.size())
                .closedPositions(closedPositions.size())
                .build();
    }

    public RiskReport.ExposureSummary calculateExposure() {
        List<Position> openPositions = positionRepository.findByStatus(Position.PositionStatus.OPEN);

        BigDecimal longExposure = BigDecimal.ZERO;
        BigDecimal shortExposure = BigDecimal.ZERO;
        Map<String, BigDecimal> byAssetType = new HashMap<>();
        Map<String, BigDecimal> bySymbol = new HashMap<>();

        for (Position p : openPositions) {
            BigDecimal notional = p.getNotionalValue().abs();

            if (p.getSide() == Position.Side.LONG) {
                longExposure = longExposure.add(notional);
            } else {
                shortExposure = shortExposure.add(notional);
            }

            byAssetType.merge(p.getAssetType().name(), notional, BigDecimal::add);
            bySymbol.merge(p.getSymbol(), notional, BigDecimal::add);
        }

        return RiskReport.ExposureSummary.builder()
                .grossExposure(longExposure.add(shortExposure))
                .netExposure(longExposure.subtract(shortExposure))
                .longExposure(longExposure)
                .shortExposure(shortExposure)
                .exposureByAssetType(byAssetType)
                .exposureBySymbol(bySymbol)
                .build();
    }

    public RiskReport.VarResult calculateVar() {
        BigDecimal totalExposure = positionRepository.getTotalNotionalExposure();
        if (totalExposure == null) totalExposure = BigDecimal.ZERO;

        BigDecimal var95 = pricingService.calculateVar(totalExposure, 0.95, varHorizonDays);
        BigDecimal var99 = pricingService.calculateVar(totalExposure, 0.99, varHorizonDays);

        return RiskReport.VarResult.builder()
                .var95(var95)
                .var99(var99)
                .horizonDays(varHorizonDays)
                .method("Parametric (Variance-Covariance)")
                .build();
    }

    public RiskReport.GreeksSummary calculatePortfolioGreeks() {
        List<Position> openPositions = positionRepository.findByStatus(Position.PositionStatus.OPEN);

        BigDecimal totalDelta = BigDecimal.ZERO;
        BigDecimal totalGamma = BigDecimal.ZERO;
        BigDecimal totalVega = BigDecimal.ZERO;
        BigDecimal totalTheta = BigDecimal.ZERO;

        for (Position p : openPositions) {
            BigDecimal qty = p.getQuantity();
            if (p.getDelta() != null) totalDelta = totalDelta.add(p.getDelta().multiply(qty));
            if (p.getGamma() != null) totalGamma = totalGamma.add(p.getGamma().multiply(qty));
            if (p.getVega() != null) totalVega = totalVega.add(p.getVega().multiply(qty));
            if (p.getTheta() != null) totalTheta = totalTheta.add(p.getTheta().multiply(qty));
        }

        return RiskReport.GreeksSummary.builder()
                .portfolioDelta(totalDelta.setScale(4, RoundingMode.HALF_UP))
                .portfolioGamma(totalGamma.setScale(4, RoundingMode.HALF_UP))
                .portfolioVega(totalVega.setScale(4, RoundingMode.HALF_UP))
                .portfolioTheta(totalTheta.setScale(4, RoundingMode.HALF_UP))
                .build();
    }

    public RiskReport.MarginRequirements calculateMargin() {
        BigDecimal totalExposure = positionRepository.getTotalNotionalExposure();
        if (totalExposure == null) totalExposure = BigDecimal.ZERO;

        BigDecimal initialMargin = totalExposure.multiply(BigDecimal.valueOf(marginInitialPct))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal maintenanceMargin = totalExposure.multiply(BigDecimal.valueOf(marginMaintenancePct))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal excess = initialMargin.subtract(maintenanceMargin);
        BigDecimal utilization = BigDecimal.ZERO;
        if (initialMargin.compareTo(BigDecimal.ZERO) > 0) {
            utilization = maintenanceMargin.divide(initialMargin, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return RiskReport.MarginRequirements.builder()
                .initialMargin(initialMargin)
                .maintenanceMargin(maintenanceMargin)
                .excessMargin(excess)
                .marginUtilization(utilization)
                .build();
    }
}
