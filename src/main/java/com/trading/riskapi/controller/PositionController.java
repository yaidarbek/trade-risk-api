package com.trading.riskapi.controller;

import com.trading.riskapi.dto.PositionDTO;
import com.trading.riskapi.model.Position;
import com.trading.riskapi.service.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/positions")
@RequiredArgsConstructor
public class PositionController {

    private final PositionService positionService;

    @GetMapping
    public ResponseEntity<List<PositionDTO>> getAllPositions(
            @RequestParam(required = false) String symbol) {
        if (symbol != null) {
            return ResponseEntity.ok(positionService.getPositionsBySymbol(symbol));
        }
        return ResponseEntity.ok(positionService.getAllOpenPositions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PositionDTO> getPosition(@PathVariable Long id) {
        return ResponseEntity.ok(positionService.getPosition(id));
    }

    @PutMapping("/{id}/price")
    public ResponseEntity<PositionDTO> updatePrice(
            @PathVariable Long id,
            @RequestParam BigDecimal price) {
        Position updated = positionService.updatePrice(id, price);
        return ResponseEntity.ok(PositionDTO.fromEntity(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<PositionDTO> closePosition(
            @PathVariable Long id,
            @RequestParam BigDecimal closePrice) {
        Position closed = positionService.closePosition(id, closePrice);
        return ResponseEntity.ok(PositionDTO.fromEntity(closed));
    }
}
