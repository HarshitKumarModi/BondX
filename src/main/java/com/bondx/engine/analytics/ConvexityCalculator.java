
package com.bondx.engine.analytics;

import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.MarketData;
import com.bondx.engine.conventions.DayCountCalculator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class ConvexityCalculator {

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    public BigDecimal calculateConvexity(
            BondTerms terms,
            MarketData marketData,
            List<CashFlow> cashFlows) {

        Objects.requireNonNull(terms);
        Objects.requireNonNull(marketData);
        Objects.requireNonNull(cashFlows);

        LocalDate settlementDate = marketData.getSettlementDate();
        int frequency = marketData.getCompoundingPeriodsPerYear();

        if (cashFlows.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cash flows cannot be empty");
        }

        if (settlementDate.isBefore(terms.getIssueDate())
                || !settlementDate.isBefore(terms.getMaturityDate())) {
            throw new IllegalArgumentException(
                    "Settlement must be within the bond's life");
        }

        double annualYield =
                marketData.getAnnualYield().doubleValue();

        double base = 1.0 + annualYield / frequency;

        if (base <= 0.0 || !Double.isFinite(base)) {
            throw new IllegalArgumentException(
                    "Invalid yield for convexity calculation");
        }

        double price = 0.0;
        double convexityNumerator = 0.0;

        for (CashFlow cashFlow : cashFlows) {

            if (!cashFlow.getPaymentDate().isAfter(settlementDate)) {
                continue;
            }

            BigDecimal time = dayCountCalculator.calculateYearFraction(
                    settlementDate,
                    cashFlow.getPaymentDate(),
                    terms.getDayCountConvention()
            );

            double years = time.doubleValue();
            double exponent = years * frequency;

            double discountFactor =
                    StrictMath.pow(base, exponent);

            double presentValue =
                    cashFlow.getTotalAmount().doubleValue()
                            / discountFactor;

            price += presentValue;

            double convexityWeight =
                    years * (years + 1.0 / frequency);

            convexityNumerator +=
                    presentValue * convexityWeight;
        }

        if (price <= 0.0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException(
                    "Unable to calculate convexity");
        }

        double convexity =
                convexityNumerator / (price * base * base);

        if (!Double.isFinite(convexity)) {
            throw new ArithmeticException(
                    "Invalid convexity result");
        }

        return BigDecimal.valueOf(convexity);
    }
}
