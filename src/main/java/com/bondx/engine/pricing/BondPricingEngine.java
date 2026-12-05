
package com.bondx.engine.pricing;

import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.MarketData;
import com.bondx.domain.model.PricingResult;
import com.bondx.domain.model.CouponPeriod;
import com.bondx.engine.conventions.DayCountCalculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class BondPricingEngine {

    private static final MathContext MC = MathContext.DECIMAL128;

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    private final AccruedInterestCalculator accruedInterestCalculator =
            new AccruedInterestCalculator();

    public PricingResult calculateDirtyPrice(
            BondTerms terms,
            MarketData marketData,
            List<CashFlow> cashFlows) {

        BigDecimal dirtyPrice = calculatePresentValue(
                terms, marketData, cashFlows);

        return new PricingResult(dirtyPrice, BigDecimal.ZERO);
    }

    public PricingResult calculateDirtyPrice(
            BondTerms terms,
            MarketData marketData,
            List<CouponPeriod> schedule,
            List<CashFlow> cashFlows) {

        BigDecimal dirtyPrice = calculatePresentValue(
                terms, marketData, cashFlows);

        BigDecimal accruedInterest = accruedInterestCalculator.calculate(
                terms,
                marketData.getSettlementDate(),
                schedule,
                cashFlows
        );

        return new PricingResult(dirtyPrice, accruedInterest);
    }

    private BigDecimal calculatePresentValue(
            BondTerms terms,
            MarketData marketData,
            List<CashFlow> cashFlows) {

        Objects.requireNonNull(terms, "Bond terms are required");
        Objects.requireNonNull(marketData, "Market data is required");
        Objects.requireNonNull(cashFlows, "Cash flows are required");

        LocalDate settlementDate = marketData.getSettlementDate();

        if (settlementDate.isBefore(terms.getIssueDate())
                || settlementDate.isAfter(terms.getMaturityDate())) {
            throw new IllegalArgumentException(
                    "Settlement date must be within the bond's life");
        }

        if (cashFlows.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cash flows cannot be empty");
        }

        int frequency = marketData.getCompoundingPeriodsPerYear();

        BigDecimal periodicRate = marketData.getAnnualYield()
                .divide(BigDecimal.valueOf(frequency), MC);

        BigDecimal discountBase = BigDecimal.ONE.add(periodicRate);

        BigDecimal dirtyPrice = BigDecimal.ZERO;

        for (CashFlow cashFlow : cashFlows) {

            LocalDate paymentDate = cashFlow.getPaymentDate();

            if (!paymentDate.isAfter(settlementDate)) {
                continue;
            }

            BigDecimal time = dayCountCalculator.calculateYearFraction(
                    settlementDate,
                    paymentDate,
                    terms.getDayCountConvention()
            );

            BigDecimal exponent = time.multiply(
                    BigDecimal.valueOf(frequency), MC);

            double discountFactor = StrictMath.pow(
                    discountBase.doubleValue(),
                    exponent.doubleValue()
            );

            if (!Double.isFinite(discountFactor)
                    || discountFactor <= 0.0) {
                throw new ArithmeticException(
                        "Invalid discount factor");
            }

            BigDecimal presentValue = cashFlow.getTotalAmount()
                    .divide(BigDecimal.valueOf(discountFactor), MC);

            dirtyPrice = dirtyPrice.add(presentValue, MC);
        }

        if (dirtyPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "No future positive cash flows available for pricing");
        }

        return dirtyPrice;
    }
}
