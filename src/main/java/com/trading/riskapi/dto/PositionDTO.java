package com.trading.riskapi.dto;

import com.trading.riskapi.model.Position;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PositionDTO {

    private Long id;
    private String symbol;
    private Position.AssetType assetType;
    private Position.Side side;
    private BigDecimal quantity;
    private BigDecimal entryPrice;
    private BigDecimal currentPrice;
    private BigDecimal notionalValue;
    private BigDecimal unrealizedPnl;
    private BigDecimal pnlPercentage;
    private Greeks greeks;
    private Position.PositionStatus status;
    private LocalDateTime createdAt;

    @Data
    @Builder
    public static class Greeks {
        private BigDecimal delta;
        private BigDecimal gamma;
        private BigDecimal vega;
        private BigDecimal theta;
    }

    public static PositionDTO fromEntity(Position p) {
        BigDecimal pnlPct = BigDecimal.ZERO;
        if (p.getUnrealizedPnl() != null && p.getNotionalValue() != null
                && p.getNotionalValue().compareTo(BigDecimal.ZERO) != 0) {
            pnlPct = p.getUnrealizedPnl()
                    .divide(p.getNotionalValue(), 6, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return PositionDTO.builder()
                .id(p.getId())
                .symbol(p.getSymbol())
                .assetType(p.getAssetType())
                .side(p.getSide())
                .quantity(p.getQuantity())
                .entryPrice(p.getEntryPrice())
                .currentPrice(p.getCurrentPrice())
                .notionalValue(p.getNotionalValue())
                .unrealizedPnl(p.getUnrealizedPnl())
                .pnlPercentage(pnlPct)
                .greeks(Greeks.builder()
                        .delta(p.getDelta())
                        .gamma(p.getGamma())
                        .vega(p.getVega())
                        .theta(p.getTheta())
                        .build())
                .status(p.getStatus())
                .createdAt(p.getCreatedAt())
                .build();
    }
}
