package com.trading.riskapi;

import com.trading.riskapi.dto.TradeRequest;
import com.trading.riskapi.model.Position;
import com.trading.riskapi.model.Trade;
import com.trading.riskapi.service.PricingService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    void testCallOptionPricing() {
        BigDecimal spot = new BigDecimal("100");
        BigDecimal strike = new BigDecimal("100");
        double tte = 1.0;  // 1 year

        PricingService.OptionPricing result = pricingService.priceOption(
                spot, strike, tte, Position.OptionType.CALL);

        // ATM call should have delta ~ 0.5-0.6
        assertTrue(result.delta().doubleValue() > 0.4);
        assertTrue(result.delta().doubleValue() < 0.7);

        // Price should be positive
        assertTrue(result.price().doubleValue() > 0);

        // Gamma should be positive
        assertTrue(result.gamma().doubleValue() > 0);

        // Vega should be positive
        assertTrue(result.vega().doubleValue() > 0);
    }

    @Test
    void testPutOptionPricing() {
        BigDecimal spot = new BigDecimal("100");
        BigDecimal strike = new BigDecimal("100");
        double tte = 1.0;

        PricingService.OptionPricing result = pricingService.priceOption(
                spot, strike, tte, Position.OptionType.PUT);

        // ATM put should have delta ~ -0.4 to -0.6
        assertTrue(result.delta().doubleValue() < 0);
        assertTrue(result.delta().doubleValue() > -0.7);

        // Price should be positive
        assertTrue(result.price().doubleValue() > 0);
    }

    @Test
    void testDeepInTheMoneyCall() {
        BigDecimal spot = new BigDecimal("150");
        BigDecimal strike = new BigDecimal("100");
        double tte = 0.5;

        PricingService.OptionPricing result = pricingService.priceOption(
                spot, strike, tte, Position.OptionType.CALL);

        // Deep ITM call delta should be close to 1
        assertTrue(result.delta().doubleValue() > 0.9);

        // Price should be at least intrinsic value
        assertTrue(result.price().doubleValue() >= 50);
    }

    @Test
    void testDeepOutOfTheMoneyPut() {
        BigDecimal spot = new BigDecimal("150");
        BigDecimal strike = new BigDecimal("100");
        double tte = 0.25;

        PricingService.OptionPricing result = pricingService.priceOption(
                spot, strike, tte, Position.OptionType.PUT);

        // Deep OTM put delta should be close to 0
        assertTrue(result.delta().doubleValue() > -0.1);

        // Price should be near zero
        assertTrue(result.price().doubleValue() < 1);
    }

    @Test
    void testVarCalculation() {
        BigDecimal portfolioValue = new BigDecimal("1000000");

        BigDecimal var95 = pricingService.calculateVar(portfolioValue, 0.95, 10);
        BigDecimal var99 = pricingService.calculateVar(portfolioValue, 0.99, 10);

        // VaR should be positive
        assertTrue(var95.doubleValue() > 0);
        assertTrue(var99.doubleValue() > 0);

        // 99% VaR > 95% VaR
        assertTrue(var99.doubleValue() > var95.doubleValue());

        // Sanity check: VaR shouldn't exceed portfolio value
        assertTrue(var99.doubleValue() < portfolioValue.doubleValue());
    }

    @Test
    void testTimeToExpiry() {
        LocalDateTime future = LocalDateTime.now().plusDays(365);
        double tte = pricingService.timeToExpiry(future);

        // Should be approximately 1 year
        assertTrue(tte > 0.9 && tte < 1.1);
    }
}
