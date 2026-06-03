package com.trading.riskapi.controller;

import com.trading.riskapi.dto.TradeRequest;
import com.trading.riskapi.model.Trade;
import com.trading.riskapi.service.TradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;

    @GetMapping
    public ResponseEntity<List<Trade>> getTrades(
            @RequestParam(required = false) String symbol,
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to) {
        if (symbol != null) {
            return ResponseEntity.ok(tradeService.getTradesBySymbol(symbol));
        }
        if (from != null && to != null) {
            return ResponseEntity.ok(tradeService.getTradesByDateRange(from, to));
        }
        return ResponseEntity.ok(tradeService.getAllTrades());
    }

    @PostMapping
    public ResponseEntity<Trade> bookTrade(@Valid @RequestBody TradeRequest request) {
        Trade trade = tradeService.bookTrade(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(trade);
    }

    @GetMapping("/{id}/status")
    public ResponseEntity<Trade> getTradeStatus(@PathVariable Long id) {
        Trade trade = tradeService.getTradeByRef("TRD-" + id);
        return ResponseEntity.ok(trade);
    }

    @PostMapping("/{id}/settle")
    public ResponseEntity<Trade> settleTrade(@PathVariable Long id) {
        Trade trade = tradeService.settleTrade(id);
        return ResponseEntity.ok(trade);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<Trade> cancelTrade(@PathVariable Long id) {
        Trade trade = tradeService.cancelTrade(id);
        return ResponseEntity.ok(trade);
    }
}
