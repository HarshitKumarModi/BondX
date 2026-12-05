
package com.bondx.engine.analytics;

import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.engine.conventions.DayCountCalculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class YtmCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;
    private static final int MAX_ITERATIONS = 300;
    private static final double TOLERANCE = 1.0e-12;

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    public BigDecimal calculateYtm(
            BondTerms terms,
            LocalDate settlementDate,
            List<CashFlow> cashFlows,
            BigDecimal targetDirtyPrice,
            int frequency) {

        Objects.requireNonNull(terms);
        Objects.requireNonNull(settlementDate);
        Objects.requireNonNull(cashFlows);
        Objects.requireNonNull(targetDirtyPrice);

        if (targetDirtyPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Target price must be positive");
        }

        if (cashFlows.isEmpty() || frequency <= 0) {
            throw new IllegalArgumentException(
                    "Valid cash flows and frequency are required");
        }

        if (settlementDate.isBefore(terms.getIssueDate())
                || !settlementDate.isBefore(terms.getMaturityDate())) {
            throw new IllegalArgumentException(
                    "Settlement must be within the bond's life");
        }

        boolean hasFutureCashFlow = cashFlows.stream()
                .anyMatch(cf -> cf.getPaymentDate().isAfter(settlementDate));

        if (!hasFutureCashFlow) {
            throw new IllegalArgumentException(
                    "No future cash flows available");
        }

        double target = targetDirtyPrice.doubleValue();

        if (!Double.isFinite(target)) {
            throw new IllegalArgumentException("Invalid target price");
        }

        double low = -frequency + 1.0e-10;
        double high = 1.0;

        double lowPrice = calculatePrice(
                terms, settlementDate, cashFlows, low, frequency);

        double highPrice = calculatePrice(
                terms, settlementDate, cashFlows, high, frequency);

        int expansionCount = 0;

        while (highPrice > target && expansionCount < 100) {
            high = high * 2.0 + 1.0;

            highPrice = calculatePrice(
                    terms, settlementDate, cashFlows, high, frequency);

            expansionCount++;
        }

        if (lowPrice < target || highPrice > target) {
            throw new IllegalArgumentException(
                    "Unable to bracket a valid YTM for the target price");
        }

        double mid = 0.0;

        for (int i = 0; i < MAX_ITERATIONS; i++) {

            mid = (low + high) / 2.0;

            double calculatedPrice = calculatePrice(
                    terms, settlementDate, cashFlows, mid, frequency);

            if (Math.abs(calculatedPrice - target)
                    <= TOLERANCE * Math.max(1.0, target)) {
                return BigDecimal.valueOf(mid);
            }

            if (calculatedPrice > target) {
                low = mid;
            } else {
                high = mid;
            }
        }

        if (Math.abs(calculatePrice(
                terms, settlementDate, cashFlows, mid, frequency) - target)
                > TOLERANCE * Math.max(1.0, target)) {
            throw new ArithmeticException(
                    "YTM solver did not converge");
        }

        return BigDecimal.valueOf(mid);
    }

    private double calculatePrice(
            BondTerms terms,
            LocalDate settlementDate,
            List<CashFlow> cashFlows,
            double annualYield,
            int frequency) {

        double periodicRate = annualYield / frequency;
        double base = 1.0 + periodicRate;

        if (base <= 0.0 || !Double.isFinite(base)) {
            return Double.POSITIVE_INFINITY;
        }

        double price = 0.0;

        for (CashFlow cashFlow : cashFlows) {

            if (!cashFlow.getPaymentDate().isAfter(settlementDate)) {
                continue;
            }

            BigDecimal time = dayCountCalculator.calculateYearFraction(
                    settlementDate,
                    cashFlow.getPaymentDate(),
                    terms.getDayCountConvention()
            );

            double exponent = time.doubleValue() * frequency;

            double discountFactor = StrictMath.pow(base, exponent);

            double presentValue =
                    cashFlow.getTotalAmount().doubleValue()
                            / discountFactor;

            price += presentValue;
        }

        return price;
    }
}
