
package com.bondx.engine;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.MarketData;
import com.bondx.engine.analytics.YtmCalculator;
import com.bondx.engine.pricing.BondPricingEngine;
import com.bondx.engine.schedule.CashFlowGenerator;
import com.bondx.engine.schedule.CouponScheduleGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class YtmCalculatorTest {

    @Test
    void shouldRecoverKnownYieldFromBondPrice() {

        BondTerms terms = new BondTerms(
                new BigDecimal("10000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACT_365
        );

        LocalDate settlement = LocalDate.of(2025, 7, 1);

        CouponScheduleGenerator scheduleGenerator =
                new CouponScheduleGenerator();

        CashFlowGenerator cashFlowGenerator =
                new CashFlowGenerator();

        List<CashFlow> cashFlows = cashFlowGenerator.generateCashFlows(
                terms,
                scheduleGenerator.generateSchedule(terms)
        );

        BigDecimal knownYield = new BigDecimal("0.07");

        MarketData marketData = new MarketData(
                settlement,
                knownYield,
                2
        );

        BondPricingEngine pricingEngine = new BondPricingEngine();

        BigDecimal marketPrice = pricingEngine.calculateDirtyPrice(
                terms,
                marketData,
                scheduleGenerator.generateSchedule(terms),
                cashFlows
        ).getDirtyPrice();

        YtmCalculator calculator = new YtmCalculator();

        BigDecimal calculatedYield = calculator.calculateYtm(
                terms,
                settlement,
                cashFlows,
                marketPrice,
                2
        );

        assertEquals(
                0,
                knownYield.compareTo(calculatedYield.setScale(2,
                        java.math.RoundingMode.HALF_UP))
        );
    }

    @Test
    void shouldRejectZeroOrNegativeTargetPrice() {

        YtmCalculator calculator = new YtmCalculator();

        BondTerms terms = createTerms();

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculateYtm(
                        terms,
                        LocalDate.of(2025, 7, 1),
                        List.of(new CashFlow(
                                LocalDate.of(2026, 1, 1),
                                new BigDecimal("400"),
                                BigDecimal.ZERO
                        )),
                        BigDecimal.ZERO,
                        2
                )
        );
    }

    @Test
    void shouldRejectInvalidFrequency() {

        YtmCalculator calculator = new YtmCalculator();

        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculateYtm(
                        createTerms(),
                        LocalDate.of(2025, 7, 1),
                        List.of(new CashFlow(
                                LocalDate.of(2026, 1, 1),
                                new BigDecimal("400"),
                                BigDecimal.ZERO
                        )),
                        new BigDecimal("400"),
                        0
                )
        );
    }

    private BondTerms createTerms() {

        return new BondTerms(
                new BigDecimal("10000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACT_365
        );
    }
}
