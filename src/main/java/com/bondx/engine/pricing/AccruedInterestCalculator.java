
package com.bondx.engine.pricing;

import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.CouponPeriod;
import com.bondx.engine.conventions.DayCountCalculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class AccruedInterestCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;

    private final DayCountCalculator dayCountCalculator =
            new DayCountCalculator();

    public BigDecimal calculate(
            BondTerms terms,
            LocalDate settlementDate,
            List<CouponPeriod> schedule,
            List<CashFlow> cashFlows) {

        Objects.requireNonNull(terms);
        Objects.requireNonNull(settlementDate);
        Objects.requireNonNull(schedule);
        Objects.requireNonNull(cashFlows);

        if (settlementDate.isBefore(terms.getIssueDate())
                || !settlementDate.isBefore(terms.getMaturityDate())) {
            throw new IllegalArgumentException(
                    "Settlement must be within the bond's life");
        }

        if (schedule.size() != cashFlows.size()) {
            throw new IllegalArgumentException(
                    "Schedule and cash flow counts must match");
        }

        for (int i = 0; i < schedule.size(); i++) {

            CouponPeriod period = schedule.get(i);
            CashFlow cashFlow = cashFlows.get(i);

            if (!period.getEndDate().equals(cashFlow.getPaymentDate())) {
                throw new IllegalArgumentException(
                        "Schedule and cash flow dates do not match");
            }

            if (!settlementDate.isBefore(period.getEndDate())) {
                continue;
            }

            if (settlementDate.isBefore(period.getStartDate())) {
                return BigDecimal.ZERO;
            }

            BigDecimal fullPeriodFraction =
                    dayCountCalculator.calculateYearFraction(
                            period.getStartDate(),
                            period.getEndDate(),
                            terms.getDayCountConvention()
                    );

            BigDecimal elapsedFraction =
                    dayCountCalculator.calculateYearFraction(
                            period.getStartDate(),
                            settlementDate,
                            terms.getDayCountConvention()
                    );

            if (fullPeriodFraction.signum() == 0) {
                throw new IllegalArgumentException(
                        "Coupon period cannot have zero duration");
            }

            return cashFlow.getCouponAmount()
                    .multiply(elapsedFraction, MC)
                    .divide(fullPeriodFraction, MC);
        }

        return BigDecimal.ZERO;
    }
}
