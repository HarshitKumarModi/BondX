
package com.bondx.engine;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CouponPeriod;
import com.bondx.engine.schedule.CouponScheduleGenerator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CouponScheduleGeneratorTest {

    private final CouponScheduleGenerator generator =
            new CouponScheduleGenerator();

    @Test
    void shouldGenerateSemiAnnualSchedule() {

        BondTerms terms = new BondTerms(
                new BigDecimal("10000"),
                new BigDecimal("0.08"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACT_365
        );

        List<CouponPeriod> periods =
                generator.generateSchedule(terms);

        assertEquals(4, periods.size());

        assertEquals(
                LocalDate.of(2026, 1, 1),
                periods.get(0).getStartDate()
        );

        assertEquals(
                LocalDate.of(2026, 7, 1),
                periods.get(0).getEndDate()
        );

        assertEquals(
                LocalDate.of(2028, 1, 1),
                periods.get(3).getEndDate()
        );
    }

    @Test
    void shouldGenerateAnnualSchedule() {

        BondTerms terms = new BondTerms(
                new BigDecimal("10000"),
                new BigDecimal("0.06"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2029, 1, 1),
                CouponFrequency.ANNUAL,
                DayCountConvention.ACT_365
        );

        List<CouponPeriod> periods =
                generator.generateSchedule(terms);

        assertEquals(3, periods.size());

        assertEquals(
                LocalDate.of(2027, 1, 1),
                periods.get(0).getEndDate()
        );
    }

    @Test
    void shouldHandleInitialStubPeriod() {

        BondTerms terms = new BondTerms(
                new BigDecimal("10000"),
                new BigDecimal("0.08"),
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMI_ANNUAL,
                DayCountConvention.ACT_365
        );

        List<CouponPeriod> periods =
                generator.generateSchedule(terms);

        assertEquals(2, periods.size());

        assertEquals(
                LocalDate.of(2026, 1, 15),
                periods.get(0).getStartDate()
        );

        assertEquals(
                LocalDate.of(2026, 7, 1),
                periods.get(0).getEndDate()
        );

        assertEquals(
                LocalDate.of(2027, 1, 1),
                periods.get(1).getEndDate()
        );
    }

    @Test
    void shouldReturnChronologicalPeriods() {

        BondTerms terms = new BondTerms(
                new BigDecimal("10000"),
                new BigDecimal("0.08"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2028, 1, 1),
                CouponFrequency.QUARTERLY,
                DayCountConvention.ACT_365
        );

        List<CouponPeriod> periods =
                generator.generateSchedule(terms);

        for (int i = 1; i < periods.size(); i++) {
            assertEquals(
                    periods.get(i - 1).getEndDate(),
                    periods.get(i).getStartDate()
            );
        }
    }
}
