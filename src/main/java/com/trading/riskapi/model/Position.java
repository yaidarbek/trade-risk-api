package com.trading.riskapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "positions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetType assetType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Side side;

    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal quantity;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal entryPrice;

    @Column(precision = 18, scale = 4)
    private BigDecimal currentPrice;

    @Column(precision = 18, scale = 4)
    private BigDecimal strikePrice;

    private LocalDateTime expiryDate;

    @Enumerated(EnumType.STRING)
    private OptionType optionType;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal notionalValue;

    @Column(precision = 18, scale = 4)
    private BigDecimal unrealizedPnl;

    @Column(precision = 10, scale = 6)
    private BigDecimal delta;

    @Column(precision = 10, scale = 6)
    private BigDecimal gamma;

    @Column(precision = 10, scale = 6)
    private BigDecimal vega;

    @Column(precision = 10, scale = 6)
    private BigDecimal theta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PositionStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    private LocalDateTime closedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        status = PositionStatus.OPEN;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum AssetType {
        EQUITY, OPTION, FUTURE, SWAP
    }

    public enum Side {
        LONG, SHORT
    }

    public enum OptionType {
        CALL, PUT
    }

    public enum PositionStatus {
        OPEN, CLOSED, EXPIRED
    }
}
