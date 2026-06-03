package com.trading.riskapi.dto;

import com.trading.riskapi.model.Position;
import com.trading.riskapi.model.Trade;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TradeRequest {

    @NotNull(message = "Symbol is required")
    private String symbol;

    @NotNull(message = "Asset type is required")
    private Position.AssetType assetType;

    @NotNull(message = "Side is required")
    private Position.Side side;

    @NotNull(message = "Action is required")
    private Trade.TradeAction action;

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private BigDecimal quantity;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    private BigDecimal strikePrice;
    private LocalDateTime expiryDate;
    private Position.OptionType optionType;
}
