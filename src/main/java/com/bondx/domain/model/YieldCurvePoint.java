
package com.bondx.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public class YieldCurvePoint {

    private final BigDecimal tenorInYears;
    private final BigDecimal annualYield;

    public YieldCurvePoint(
            BigDecimal tenorInYears,
            BigDecimal annualYield) {

        this.tenorInYears = Objects.requireNonNull(tenorInYears);
        this.annualYield = Objects.requireNonNull(annualYield);

        if (tenorInYears.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Tenor must be positive");
        }

        if (annualYield.compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new IllegalArgumentException(
                    "Annual yield must be greater than -100%");
        }
    }

    public BigDecimal getTenorInYears() {
        return tenorInYears;
    }

    public BigDecimal getAnnualYield() {
        return annualYield;
    }
}
