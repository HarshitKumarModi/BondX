
package com.bondx.engine;

import com.bondx.domain.enums.DayCountConvention;
import com.bondx.engine.conventions.DayCountCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DayCountCalculatorTest {

    private final DayCountCalculator calculator =
            new DayCountCalculator();

    @Test
    void shouldCalculateAct365() {
        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 4, 1),
                DayCountConvention.ACT_365
        );

        BigDecimal expected = BigDecimal.valueOf(90)
                .divide(BigDecimal.valueOf(365), MathContext.DECIMAL128);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void shouldCalculateAct360() {
        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 4, 1),
                DayCountConvention.ACT_360
        );

        assertEquals(0, new BigDecimal("0.25").compareTo(result));
    }

    @Test
    void shouldCountLeapYearDaysCorrectly() {
        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2024, 2, 28),
                LocalDate.of(2024, 3, 1),
                DayCountConvention.ACT_365
        );

        BigDecimal expected = BigDecimal.valueOf(2)
                .divide(BigDecimal.valueOf(365), MathContext.DECIMAL128);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void shouldCalculateThirty360() {
        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2024, 1, 15),
                LocalDate.of(2024, 2, 15),
                DayCountConvention.THIRTY_360
        );

        BigDecimal expected = BigDecimal.valueOf(30)
                .divide(BigDecimal.valueOf(360), MathContext.DECIMAL128);

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    void shouldReturnZeroForSameDates() {
        LocalDate date = LocalDate.of(2026, 1, 1);

        BigDecimal result = calculator.calculateYearFraction(
                date, date, DayCountConvention.ACT_365
        );

        assertEquals(0, BigDecimal.ZERO.compareTo(result));
    }

    @Test
    void shouldRejectReverseDateRange() {
        assertThrows(IllegalArgumentException.class, () ->
                calculator.calculateYearFraction(
                        LocalDate.of(2026, 4, 1),
                        LocalDate.of(2026, 1, 1),
                        DayCountConvention.ACT_365
                )
        );
    }


    @Test
    void shouldHandleFebruaryMonthEndInThirty360() {
        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2024, 3, 31),
                DayCountConvention.THIRTY_360
        );

        assertEquals(
                0,
                new BigDecimal("0.08333333333333333333333333333333333")
                        .compareTo(result)
        );
    }

    @Test
    void shouldHandleFebruaryMonthEndToFebruaryMonthEnd() {
        BigDecimal result = calculator.calculateYearFraction(
                LocalDate.of(2024, 2, 29),
                LocalDate.of(2025, 2, 28),
                DayCountConvention.THIRTY_360
        );

        assertEquals(0, BigDecimal.ONE.compareTo(result));
    }

}
