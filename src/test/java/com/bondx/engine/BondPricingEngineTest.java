
package com.bondx.engine;

import com.bondx.domain.enums.DayCountConvention;
import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.MarketData;
import com.bondx.domain.model.PricingResult;
import com.bondx.engine.pricing.BondPricingEngine;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingEngineTest {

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

    private List<CashFlow> createCashFlows() {
        return List.of(
                new CashFlow(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("400"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("400"),
                        new BigDecimal("10000")
                )
        );
    }

    @Test
    void shouldCalculatePriceAtZeroYield() {

        MarketData marketData = new MarketData(
                LocalDate.of(2026, 1, 1),
                BigDecimal.ZERO,
                2
        );

        PricingResult result = pricingEngine.calculateDirtyPrice(
                createTerms(), marketData, createCashFlows()
        );

        assertEquals(
                0,
                new BigDecimal("10800")
                        .compareTo(result.getDirtyPrice())
        );
    }

    @Test
    void shouldReturnLowerPriceAtHigherYield() {

        MarketData lowYield = new MarketData(
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.04"),
                2
        );

        MarketData highYield = new MarketData(
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.10"),
                2
        );

        BigDecimal lowYieldPrice =
                pricingEngine.calculateDirtyPrice(
                        createTerms(), lowYield, createCashFlows()
                ).getDirtyPrice();

        BigDecimal highYieldPrice =
                pricingEngine.calculateDirtyPrice(
                        createTerms(), highYield, createCashFlows()
                ).getDirtyPrice();

        assertTrue(lowYieldPrice.compareTo(highYieldPrice) > 0);
    }

    @Test
    void shouldIgnoreAlreadyPaidCashFlows() {

        MarketData marketData = new MarketData(
                LocalDate.of(2026, 7, 1),
                BigDecimal.ZERO,
                2
        );

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2026, 6, 1),
                        new BigDecimal("400"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("400"),
                        new BigDecimal("10000")
                )
        );

        PricingResult result = pricingEngine.calculateDirtyPrice(
                createTerms(), marketData, cashFlows
        );

        assertEquals(
                0,
                new BigDecimal("10400")
                        .compareTo(result.getDirtyPrice())
        );
    }

    @Test
    void shouldRejectSettlementAfterMaturity() {

        MarketData marketData = new MarketData(
                LocalDate.of(2027, 1, 2),
                new BigDecimal("0.07"),
                2
        );

        assertThrows(IllegalArgumentException.class, () ->
                pricingEngine.calculateDirtyPrice(
                        createTerms(), marketData, createCashFlows()
                )
        );
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        MarketData marketData = new MarketData(
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.07"),
                2
        );

        assertThrows(IllegalArgumentException.class, () ->
                pricingEngine.calculateDirtyPrice(
                        createTerms(), marketData, List.of()
                )
        );
    }

    @Test
    void shouldRejectCashFlowsWithNoFuturePayments() {

        MarketData marketData = new MarketData(
                LocalDate.of(2027, 1, 1),
                BigDecimal.ZERO,
                2
        );

        List<CashFlow> pastCashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("400"),
                        BigDecimal.ZERO
                )
        );

        assertThrows(IllegalArgumentException.class, () ->
                pricingEngine.calculateDirtyPrice(
                        createTerms(), marketData, pastCashFlows
                )
        );
    }
}
