
package com.bondx.engine.analytics;

import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.DurationResult;
import com.bondx.domain.model.MarketData;
import com.bondx.engine.conventions.DayCountCalculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class DurationCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    public DurationResult calculateDuration(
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

        BigDecimal annualYield = marketData.getAnnualYield();

        double periodicRate =
                annualYield.doubleValue() / frequency;

        double base = 1.0 + periodicRate;

        if (base <= 0.0 || !Double.isFinite(base)) {
            throw new IllegalArgumentException(
                    "Invalid yield for duration calculation");
        }

        double presentValueTotal = 0.0;
        double weightedTimeTotal = 0.0;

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

            presentValueTotal += presentValue;
            weightedTimeTotal += years * presentValue;
        }

        if (presentValueTotal <= 0.0
                || !Double.isFinite(presentValueTotal)) {
            throw new IllegalArgumentException(
                    "Unable to calculate duration from supplied cash flows");
        }

        double macaulayDuration =
                weightedTimeTotal / presentValueTotal;

        double modifiedDuration =
                macaulayDuration / base;

        return new DurationResult(
                BigDecimal.valueOf(macaulayDuration),
                BigDecimal.valueOf(modifiedDuration)
        );
    }
}
