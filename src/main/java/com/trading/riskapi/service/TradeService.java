package com.trading.riskapi.service;

import com.trading.riskapi.dto.TradeRequest;
import com.trading.riskapi.model.Position;
import com.trading.riskapi.model.Trade;
import com.trading.riskapi.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final PositionService positionService;

    public List<Trade> getAllTrades() {
        return tradeRepository.findAll();
    }

    public List<Trade> getTradesBySymbol(String symbol) {
        return tradeRepository.findBySymbol(symbol);
    }

    public List<Trade> getTradesByDateRange(LocalDateTime from, LocalDateTime to) {
        return tradeRepository.findByTradeDateBetween(from, to);
    }

    public Trade getTradeByRef(String tradeRef) {
        return tradeRepository.findByTradeRef(tradeRef)
                .orElseThrow(() -> new RuntimeException("Trade not found: " + tradeRef));
    }

    @Transactional
    public Trade bookTrade(TradeRequest request) {
        // Open or update position
        Position position = positionService.openPosition(request);

        // Create trade record
        Trade trade = Trade.builder()
                .symbol(request.getSymbol())
                .assetType(request.getAssetType())
                .side(request.getSide())
                .action(request.getAction())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .commission(request.getQuantity().multiply(request.getPrice())
                        .multiply(new BigDecimal("0.0005")))  // 5bps commission
                .notionalValue(request.getQuantity().multiply(request.getPrice()))
                .position(position)
                .status(Trade.TradeStatus.BOOKED)
                .tradeDate(LocalDateTime.now())
                .settleDate(LocalDateTime.now().plusDays(2))  // T+2 settlement
                .build();

        return tradeRepository.save(trade);
    }

    @Transactional
    public Trade settleTrade(Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found: " + tradeId));

        if (trade.getStatus() != Trade.TradeStatus.BOOKED) {
            throw new IllegalStateException("Trade cannot be settled from status: " + trade.getStatus());
        }

        trade.setStatus(Trade.TradeStatus.SETTLED);
        return tradeRepository.save(trade);
    }

    @Transactional
    public Trade cancelTrade(Long tradeId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found: " + tradeId));

        if (trade.getStatus() == Trade.TradeStatus.SETTLED) {
            throw new IllegalStateException("Cannot cancel a settled trade");
        }

        trade.setStatus(Trade.TradeStatus.CANCELLED);
        return tradeRepository.save(trade);
    }

    public long getPendingTradeCount() {
        return tradeRepository.countPendingTrades();
    }
}
