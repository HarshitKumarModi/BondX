
package com.bondx.engine;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.MarketData;
import com.bondx.domain.model.PricingResult;
import com.bondx.engine.pricing.BondPricingEngine;
import com.bondx.engine.schedule.CashFlowGenerator;
import com.bondx.engine.schedule.CouponScheduleGenerator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccruedInterestCalculatorTest {

    private final CouponScheduleGenerator scheduleGenerator =
            new CouponScheduleGenerator();

    private final CashFlowGenerator cashFlowGenerator =
            new CashFlowGenerator();

    private final BondPricingEngine pricingEngine =
            new BondPricingEngine();

    private BondTerms createTerms() {
        return new BondTerms(
                new BigDecimal("10000"),
                new BigDecimal("0.08"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACT_365
        );
    }

    private List<com.bondx.domain.model.CouponPeriod> createSchedule(
            BondTerms terms) {
        return scheduleGenerator.generateSchedule(terms);
    }

    private List<CashFlow> createCashFlows(
            BondTerms terms,
            List<com.bondx.domain.model.CouponPeriod> schedule) {
        return cashFlowGenerator.generateCashFlows(terms, schedule);
    }

    @Test
    void shouldCalculatePositiveAccruedInterest() {

        BondTerms terms = createTerms();

        var schedule = createSchedule(terms);
        var cashFlows = createCashFlows(terms, schedule);

        MarketData marketData = new MarketData(
                LocalDate.of(2026, 4, 1),
                new BigDecimal("0.07"),
                2
        );

        PricingResult result = pricingEngine.calculateDirtyPrice(
                terms, marketData, schedule, cashFlows
        );

        assertTrue(result.getAccruedInterest().signum() > 0);
    }

    @Test
    void shouldCalculateCleanPriceCorrectly() {

        BondTerms terms = createTerms();

        var schedule = createSchedule(terms);
        var cashFlows = createCashFlows(terms, schedule);

        MarketData marketData = new MarketData(
                LocalDate.of(2026, 4, 1),
                new BigDecimal("0.07"),
                2
        );

        PricingResult result = pricingEngine.calculateDirtyPrice(
                terms, marketData, schedule, cashFlows
        );

        BigDecimal expectedCleanPrice =
                result.getDirtyPrice().subtract(
                        result.getAccruedInterest()
                );

        assertEquals(
                0,
                expectedCleanPrice.compareTo(result.getCleanPrice())
        );
    }

    @Test
    void shouldReturnZeroAccruedInterestOnCouponDate() {

        BondTerms terms = createTerms();

        var schedule = createSchedule(terms);
        var cashFlows = createCashFlows(terms, schedule);

        MarketData marketData = new MarketData(
                LocalDate.of(2026, 7, 1),
                new BigDecimal("0.07"),
                2
        );

        PricingResult result = pricingEngine.calculateDirtyPrice(
                terms, marketData, schedule, cashFlows
        );

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(result.getAccruedInterest())
        );
    }

    @Test
    void shouldRejectSettlementOnOrAfterMaturity() {

        BondTerms terms = createTerms();

        var schedule = createSchedule(terms);
        var cashFlows = createCashFlows(terms, schedule);

        MarketData marketData = new MarketData(
                LocalDate.of(2027, 1, 1),
                new BigDecimal("0.07"),
                2
        );

        assertThrows(IllegalArgumentException.class, () ->
                pricingEngine.calculateDirtyPrice(
                        terms, marketData, schedule, cashFlows
                )
        );
    }
}
