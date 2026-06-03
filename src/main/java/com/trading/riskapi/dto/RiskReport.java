package com.trading.riskapi.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
public class RiskReport {

    private PnlSummary pnl;
    private ExposureSummary exposure;
    private VarResult valueAtRisk;
    private GreeksSummary portfolioGreeks;
    private MarginRequirements margin;

    @Data
    @Builder
    public static class PnlSummary {
        private BigDecimal realizedPnl;
        private BigDecimal unrealizedPnl;
        private BigDecimal totalPnl;
        private int openPositions;
        private int closedPositions;
    }

    @Data
    @Builder
    public static class ExposureSummary {
        private BigDecimal grossExposure;
        private BigDecimal netExposure;
        private BigDecimal longExposure;
        private BigDecimal shortExposure;
        private Map<String, BigDecimal> exposureByAssetType;
        private Map<String, BigDecimal> exposureBySymbol;
    }

    @Data
    @Builder
    public static class VarResult {
        private BigDecimal var95;
        private BigDecimal var99;
        private int horizonDays;
        private String method;
    }

    @Data
    @Builder
    public static class GreeksSummary {
        private BigDecimal portfolioDelta;
        private BigDecimal portfolioGamma;
        private BigDecimal portfolioVega;
        private BigDecimal portfolioTheta;
    }

    @Data
    @Builder
    public static class MarginRequirements {
        private BigDecimal initialMargin;
        private BigDecimal maintenanceMargin;
        private BigDecimal excessMargin;
        private BigDecimal marginUtilization;
    }
}
