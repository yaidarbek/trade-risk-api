package com.trading.riskapi.service;

import com.trading.riskapi.dto.PositionDTO;
import com.trading.riskapi.dto.TradeRequest;
import com.trading.riskapi.model.Position;
import com.trading.riskapi.repository.PositionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PositionService {

    private final PositionRepository positionRepository;
    private final PricingService pricingService;

    public List<PositionDTO> getAllOpenPositions() {
        return positionRepository.findByStatus(Position.PositionStatus.OPEN).stream()
                .map(PositionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public PositionDTO getPosition(Long id) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Position not found: " + id));
        return PositionDTO.fromEntity(position);
    }

    public List<PositionDTO> getPositionsBySymbol(String symbol) {
        return positionRepository.findOpenPositionsBySymbol(symbol).stream()
                .map(PositionDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public Position openPosition(TradeRequest request) {
        BigDecimal notional = request.getQuantity().multiply(request.getPrice());

        Position position = Position.builder()
                .symbol(request.getSymbol())
                .assetType(request.getAssetType())
                .side(request.getSide())
                .quantity(request.getQuantity())
                .entryPrice(request.getPrice())
                .currentPrice(request.getPrice())
                .strikePrice(request.getStrikePrice())
                .expiryDate(request.getExpiryDate())
                .optionType(request.getOptionType())
                .notionalValue(notional)
                .unrealizedPnl(BigDecimal.ZERO)
                .build();

        // Calculate Greeks for options
        if (request.getAssetType() == Position.AssetType.OPTION && request.getStrikePrice() != null) {
            double tte = pricingService.timeToExpiry(request.getExpiryDate());
            PricingService.OptionPricing pricing = pricingService.priceOption(
                    request.getPrice(), request.getStrikePrice(), tte, request.getOptionType());

            position.setDelta(pricing.delta());
            position.setGamma(pricing.gamma());
            position.setVega(pricing.vega());
            position.setTheta(pricing.theta());
        } else if (request.getAssetType() == Position.AssetType.EQUITY) {
            position.setDelta(request.getSide() == Position.Side.LONG
                    ? BigDecimal.ONE : BigDecimal.ONE.negate());
            position.setGamma(BigDecimal.ZERO);
            position.setVega(BigDecimal.ZERO);
            position.setTheta(BigDecimal.ZERO);
        }

        return positionRepository.save(position);
    }

    @Transactional
    public Position updatePrice(Long id, BigDecimal newPrice) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Position not found: " + id));

        position.setCurrentPrice(newPrice);

        // Recalculate unrealized PnL
        BigDecimal priceDiff = newPrice.subtract(position.getEntryPrice());
        if (position.getSide() == Position.Side.SHORT) {
            priceDiff = priceDiff.negate();
        }
        BigDecimal pnl = priceDiff.multiply(position.getQuantity());
        position.setUnrealizedPnl(pnl);

        // Update notional
        position.setNotionalValue(position.getQuantity().multiply(newPrice));

        return positionRepository.save(position);
    }

    @Transactional
    public Position closePosition(Long id, BigDecimal closePrice) {
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Position not found: " + id));

        position.setCurrentPrice(closePrice);
        position.setStatus(Position.PositionStatus.CLOSED);
        position.setClosedAt(java.time.LocalDateTime.now());

        BigDecimal priceDiff = closePrice.subtract(position.getEntryPrice());
        if (position.getSide() == Position.Side.SHORT) {
            priceDiff = priceDiff.negate();
        }
        position.setUnrealizedPnl(priceDiff.multiply(position.getQuantity()));

        return positionRepository.save(position);
    }
}
