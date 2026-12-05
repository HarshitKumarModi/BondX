
package com.bondx.engine;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.MarketData;
import com.bondx.engine.analytics.ConvexityCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConvexityCalculatorTest {

    @Test
    void shouldCalculatePositiveConvexity() {

        BigDecimal convexity =
                new ConvexityCalculator().calculateConvexity(
                        createTerms(),
                        createMarketData(),
                        createCashFlows()
                );

        assertTrue(convexity.signum() > 0);
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ConvexityCalculator().calculateConvexity(
                        createTerms(),
                        createMarketData(),
                        List.of()
                )
        );
    }

    @Test
    void shouldRejectSettlementAfterMaturity() {

        MarketData invalidMarketData = new MarketData(
                LocalDate.of(2028, 1, 2),
                new BigDecimal("0.07"),
                2
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new ConvexityCalculator().calculateConvexity(
                        createTerms(),
                        invalidMarketData,
                        createCashFlows()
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

    private MarketData createMarketData() {

        return new MarketData(
                LocalDate.of(2025, 7, 1),
                new BigDecimal("0.07"),
                2
        );
    }

    private List<CashFlow> createCashFlows() {

        return List.of(
                new CashFlow(
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("400"),
                        BigDecimal.ZERO
                ),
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
}
