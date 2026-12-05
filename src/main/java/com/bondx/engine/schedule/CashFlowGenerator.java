
package com.bondx.engine.schedule;

import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.CouponPeriod;
import com.bondx.engine.conventions.DayCountCalculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class CashFlowGenerator {

    private static final MathContext MC = MathContext.DECIMAL128;

    private final DayCountCalculator dayCountCalculator;

    public CashFlowGenerator() {
        this.dayCountCalculator = new DayCountCalculator();
    }

    public List<CashFlow> generateCashFlows(
            BondTerms terms,
            List<CouponPeriod> schedule) {

        Objects.requireNonNull(terms, "Bond terms are required");
        Objects.requireNonNull(schedule, "Schedule is required");

        if (schedule.isEmpty()) {
            throw new IllegalArgumentException(
                    "Coupon schedule cannot be empty");
        }

        List<CashFlow> cashFlows = new ArrayList<>();

        LocalDate expectedStart = terms.getIssueDate();

        for (int i = 0; i < schedule.size(); i++) {

            CouponPeriod period = Objects.requireNonNull(
                    schedule.get(i), "Coupon period cannot be null");

            if (!period.getStartDate().equals(expectedStart)) {
                throw new IllegalArgumentException(
                        "Coupon periods must be contiguous and chronological");
            }

            BigDecimal yearFraction =
                    dayCountCalculator.calculateYearFraction(
                            period.getStartDate(),
                            period.getEndDate(),
                            terms.getDayCountConvention()
                    );

            BigDecimal couponAmount = terms.getFaceValue()
                    .multiply(terms.getCouponRate(), MC)
                    .multiply(yearFraction, MC);

            boolean isMaturity =
                    period.getEndDate().equals(terms.getMaturityDate());

            BigDecimal principalAmount = isMaturity
                    ? terms.getFaceValue()
                    : BigDecimal.ZERO;

            cashFlows.add(new CashFlow(
                    period.getEndDate(),
                    couponAmount,
                    principalAmount
            ));

            expectedStart = period.getEndDate();
        }

        if (!expectedStart.equals(terms.getMaturityDate())) {
            throw new IllegalArgumentException(
                    "Schedule must end on the bond maturity date");
        }

        return Collections.unmodifiableList(cashFlows);
    }
}
