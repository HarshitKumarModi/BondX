
package com.bondx.engine;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.domain.model.DurationResult;
import com.bondx.domain.model.MarketData;
import com.bondx.engine.analytics.DurationCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DurationCalculatorTest {

    @Test
    void shouldCalculatePositiveDuration() {

        BondTerms terms = createTerms();

        MarketData marketData = createMarketData(
                new BigDecimal("0.07")
        );

        List<CashFlow> cashFlows = createCashFlows();

        DurationCalculator calculator = new DurationCalculator();

        DurationResult result = calculator.calculateDuration(
                terms,
                marketData,
                cashFlows
        );

        assertTrue(result.getMacaulayDuration().signum() > 0);
        assertTrue(result.getModifiedDuration().signum() > 0);
    }

    @Test
    void modifiedDurationShouldBeLowerThanMacaulayDuration() {

        DurationResult result = new DurationCalculator()
                .calculateDuration(
                        createTerms(),
                        createMarketData(new BigDecimal("0.07")),
                        createCashFlows()
                );

        assertTrue(
                result.getModifiedDuration()
                        .compareTo(result.getMacaulayDuration()) < 0
        );
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new DurationCalculator().calculateDuration(
                        createTerms(),
                        createMarketData(new BigDecimal("0.07")),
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
                () -> new DurationCalculator().calculateDuration(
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

    private MarketData createMarketData(BigDecimal yield) {

        return new MarketData(
                LocalDate.of(2025, 7, 1),
                yield,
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
