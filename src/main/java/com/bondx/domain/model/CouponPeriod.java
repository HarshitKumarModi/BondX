
package com.bondx.domain.model;

import java.time.LocalDate;
import java.util.Objects;

public class CouponPeriod {

    private final LocalDate startDate;
    private final LocalDate endDate;

    public CouponPeriod(LocalDate startDate, LocalDate endDate) {
        this.startDate = Objects.requireNonNull(
                startDate, "Start date is required");

        this.endDate = Objects.requireNonNull(
                endDate, "End date is required");

        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "Period end date must be after start date");
        }
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }
}
