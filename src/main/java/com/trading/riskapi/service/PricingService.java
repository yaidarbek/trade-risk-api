package com.trading.riskapi.service;

import com.trading.riskapi.model.Position;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class PricingService {

    private static final MathContext MC = new MathContext(10);
    private static final BigDecimal RISK_FREE_RATE = new BigDecimal("0.05");
    private static final BigDecimal VOLATILITY = new BigDecimal("0.20");

    /**
     * Calculate Black-Scholes option price and Greeks.
     */
    public OptionPricing priceOption(BigDecimal spot, BigDecimal strike,
                                     double timeToExpiry, Position.OptionType type) {
        double S = spot.doubleValue();
        double K = strike.doubleValue();
        double T = timeToExpiry;
        double r = RISK_FREE_RATE.doubleValue();
        double sigma = VOLATILITY.doubleValue();

        double d1 = (Math.log(S / K) + (r + 0.5 * sigma * sigma) * T) / (sigma * Math.sqrt(T));
        double d2 = d1 - sigma * Math.sqrt(T);

        double price, delta, theta;

        if (type == Position.OptionType.CALL) {
            price = S * normCdf(d1) - K * Math.exp(-r * T) * normCdf(d2);
            delta = normCdf(d1);
            theta = -(S * normPdf(d1) * sigma) / (2 * Math.sqrt(T))
                    - r * K * Math.exp(-r * T) * normCdf(d2);
        } else {
            price = K * Math.exp(-r * T) * normCdf(-d2) - S * normCdf(-d1);
            delta = normCdf(d1) - 1;
            theta = -(S * normPdf(d1) * sigma) / (2 * Math.sqrt(T))
                    + r * K * Math.exp(-r * T) * normCdf(-d2);
        }

        double gamma = normPdf(d1) / (S * sigma * Math.sqrt(T));
        double vega = S * normPdf(d1) * Math.sqrt(T) / 100;  // per 1% move

        return new OptionPricing(
                BigDecimal.valueOf(price).setScale(4, RoundingMode.HALF_UP),
                BigDecimal.valueOf(delta).setScale(6, RoundingMode.HALF_UP),
                BigDecimal.valueOf(gamma).setScale(6, RoundingMode.HALF_UP),
                BigDecimal.valueOf(vega).setScale(6, RoundingMode.HALF_UP),
                BigDecimal.valueOf(theta / 365).setScale(6, RoundingMode.HALF_UP)  // daily theta
        );
    }

    /**
     * Calculate time to expiry in years.
     */
    public double timeToExpiry(LocalDateTime expiry) {
        long days = ChronoUnit.DAYS.between(LocalDateTime.now(), expiry);
        return Math.max(days / 365.0, 0.001);
    }

    /**
     * Parametric VaR calculation (variance-covariance method).
     */
    public BigDecimal calculateVar(BigDecimal portfolioValue, double confidence, int horizonDays) {
        double zScore = confidence == 0.99 ? 2.326 : 1.645;  // 99% or 95%
        double dailyVol = VOLATILITY.doubleValue() / Math.sqrt(252);
        double var = portfolioValue.doubleValue() * zScore * dailyVol * Math.sqrt(horizonDays);
        return BigDecimal.valueOf(var).setScale(2, RoundingMode.HALF_UP);
    }

    private double normCdf(double x) {
        return 0.5 * (1 + erf(x / Math.sqrt(2)));
    }

    private double normPdf(double x) {
        return Math.exp(-0.5 * x * x) / Math.sqrt(2 * Math.PI);
    }

    private double erf(double x) {
        double t = 1.0 / (1.0 + 0.5 * Math.abs(x));
        double tau = t * Math.exp(-x * x
                - 1.26551223 + t * (1.00002368 + t * (0.37409196 + t * (0.09678418
                + t * (-0.18628806 + t * (0.27886807 + t * (-1.13520398 + t * (1.48851587
                + t * (-0.82215223 + t * 0.17087277)))))))));
        return x >= 0 ? 1 - tau : tau - 1;
    }

    public record OptionPricing(BigDecimal price, BigDecimal delta,
                                BigDecimal gamma, BigDecimal vega, BigDecimal theta) {}
}
