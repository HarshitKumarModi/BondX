
package com.bondx.engine;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CashFlow;
import com.bondx.engine.schedule.CashFlowGenerator;
import com.bondx.engine.schedule.CouponScheduleGenerator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowGeneratorTest {

    private final CouponScheduleGenerator scheduleGenerator =
            new CouponScheduleGenerator();

    private final CashFlowGenerator cashFlowGenerator =
            new CashFlowGenerator();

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

    @Test
    void shouldGenerateCorrectNumberOfCashFlows() {
        BondTerms terms = createTerms();

        var schedule = scheduleGenerator.generateSchedule(terms);

        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(terms, schedule);

        assertEquals(2, cashFlows.size());
    }

    @Test
    void shouldIncludePrincipalOnlyAtMaturity() {
        BondTerms terms = createTerms();

        var schedule = scheduleGenerator.generateSchedule(terms);

        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(terms, schedule);

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(
                        cashFlows.get(0).getPrincipalAmount())
        );

        assertEquals(
                0,
                terms.getFaceValue().compareTo(
                        cashFlows.get(1).getPrincipalAmount())
        );
    }

    @Test
    void shouldGeneratePositiveCouponPayments() {
        BondTerms terms = createTerms();

        var schedule = scheduleGenerator.generateSchedule(terms);

        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(terms, schedule);

        for (CashFlow cashFlow : cashFlows) {
            assertTrue(cashFlow.getCouponAmount().signum() > 0);
        }
    }

    @Test
    void shouldRejectEmptySchedule() {
        BondTerms terms = createTerms();

        assertThrows(IllegalArgumentException.class, () ->
                cashFlowGenerator.generateCashFlows(terms, List.of())
        );
    }

    @Test
    void shouldGenerateFinalPaymentOnMaturityDate() {
        BondTerms terms = createTerms();

        var schedule = scheduleGenerator.generateSchedule(terms);

        List<CashFlow> cashFlows =
                cashFlowGenerator.generateCashFlows(terms, schedule);

        assertEquals(
                terms.getMaturityDate(),
                cashFlows.get(cashFlows.size() - 1).getPaymentDate()
        );
    }
}
