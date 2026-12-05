
package com.bondx.engine.conventions;

import com.bondx.domain.enums.DayCountConvention;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class DayCountCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;

    public BigDecimal calculateYearFraction(
            LocalDate startDate,
            LocalDate endDate,
            DayCountConvention convention) {

        Objects.requireNonNull(startDate, "Start date is required");
        Objects.requireNonNull(endDate, "End date is required");
        Objects.requireNonNull(convention, "Convention is required");

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (startDate.equals(endDate)) {
            return BigDecimal.ZERO;
        }

        return switch (convention) {
            case ACT_365 -> actualDays(startDate, endDate)
                    .divide(BigDecimal.valueOf(365), MC);

            case ACT_360 -> actualDays(startDate, endDate)
                    .divide(BigDecimal.valueOf(360), MC);

            case THIRTY_360 -> thirty360US(startDate, endDate);
        };
    }

    private BigDecimal actualDays(
            LocalDate startDate, LocalDate endDate) {

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        return BigDecimal.valueOf(days);
    }

    private BigDecimal thirty360US(
            LocalDate startDate, LocalDate endDate) {

        int d1 = startDate.getDayOfMonth();
        int d2 = endDate.getDayOfMonth();

        int m1 = startDate.getMonthValue();
        int m2 = endDate.getMonthValue();

        int y1 = startDate.getYear();
        int y2 = endDate.getYear();

        boolean startLastDayOfFebruary =
                m1 == 2 && d1 == startDate.lengthOfMonth();

        boolean endLastDayOfFebruary =
                m2 == 2 && d2 == endDate.lengthOfMonth();

        if (startLastDayOfFebruary) {
            d1 = 30;
        }

        if (endLastDayOfFebruary && startLastDayOfFebruary) {
            d2 = 30;
        }

        if (d1 == 31) {
            d1 = 30;
        }

        if (d2 == 31 && d1 >= 30) {
            d2 = 30;
        }

        long days360 =
                360L * (y2 - y1)
                + 30L * (m2 - m1)
                + (d2 - d1);

        return BigDecimal.valueOf(days360)
                .divide(BigDecimal.valueOf(360), MC);
    }
}
