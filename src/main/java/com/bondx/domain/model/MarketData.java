
package com.bondx.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class MarketData {

    private final LocalDate settlementDate;
    private final BigDecimal annualYield;
    private final int compoundingPeriodsPerYear;

    public MarketData(
            LocalDate settlementDate,
            BigDecimal annualYield,
            int compoundingPeriodsPerYear) {

        this.settlementDate = Objects.requireNonNull(
                settlementDate, "Settlement date is required");

        this.annualYield = Objects.requireNonNull(
                annualYield, "Annual market yield is required");

        this.compoundingPeriodsPerYear = compoundingPeriodsPerYear;

        validate();
    }

    private void validate() {

        if (compoundingPeriodsPerYear <= 0) {
            throw new IllegalArgumentException(
                    "Compounding periods per year must be positive");
        }

        BigDecimal minimumYield =
                BigDecimal.valueOf(-compoundingPeriodsPerYear);

        if (annualYield.compareTo(minimumYield) <= 0) {
            throw new IllegalArgumentException(
                    "Yield must be greater than negative compounding frequency");
        }
    }

    public LocalDate getSettlementDate() {
        return settlementDate;
    }

    public BigDecimal getAnnualYield() {
        return annualYield;
    }

    public int getCompoundingPeriodsPerYear() {
        return compoundingPeriodsPerYear;
    }
}
