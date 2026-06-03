package com.trading.riskapi.controller;

import com.trading.riskapi.dto.RiskReport;
import com.trading.riskapi.service.RiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/risk")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @GetMapping
    public ResponseEntity<RiskReport> getFullRiskReport() {
        return ResponseEntity.ok(riskService.generateFullReport());
    }

    @GetMapping("/pnl")
    public ResponseEntity<RiskReport.PnlSummary> getPnl() {
        return ResponseEntity.ok(riskService.calculatePnl());
    }

    @GetMapping("/exposure")
    public ResponseEntity<RiskReport.ExposureSummary> getExposure() {
        return ResponseEntity.ok(riskService.calculateExposure());
    }

    @GetMapping("/var")
    public ResponseEntity<RiskReport.VarResult> getVar() {
        return ResponseEntity.ok(riskService.calculateVar());
    }

    @GetMapping("/greeks")
    public ResponseEntity<RiskReport.GreeksSummary> getGreeks() {
        return ResponseEntity.ok(riskService.calculatePortfolioGreeks());
    }

    @GetMapping("/margin")
    public ResponseEntity<RiskReport.MarginRequirements> getMargin() {
        return ResponseEntity.ok(riskService.calculateMargin());
    }
}
