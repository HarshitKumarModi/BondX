
package com.bondx.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public class PricingResult {

    private final BigDecimal dirtyPrice;
    private final BigDecimal accruedInterest;
    private final BigDecimal cleanPrice;

    public PricingResult(
            BigDecimal dirtyPrice,
            BigDecimal accruedInterest) {

        this.dirtyPrice = Objects.requireNonNull(dirtyPrice);
        this.accruedInterest = Objects.requireNonNull(accruedInterest);
        this.cleanPrice = dirtyPrice.subtract(accruedInterest);
    }

    public BigDecimal getDirtyPrice() {
        return dirtyPrice;
    }

    public BigDecimal getAccruedInterest() {
        return accruedInterest;
    }

    public BigDecimal getCleanPrice() {
        return cleanPrice;
    }
}
