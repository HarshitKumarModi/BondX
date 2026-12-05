
package com.bondx.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public class DemandObservation {

    private final BigDecimal bondPrice;
    private final BigDecimal quantityDemanded;

    public DemandObservation(
            BigDecimal bondPrice,
            BigDecimal quantityDemanded) {

        this.bondPrice = Objects.requireNonNull(bondPrice);
        this.quantityDemanded =
                Objects.requireNonNull(quantityDemanded);

        if (bondPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Bond price must be positive");
        }

        if (quantityDemanded.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Quantity demanded must be positive");
        }
    }

    public BigDecimal getBondPrice() {
        return bondPrice;
    }

    public BigDecimal getQuantityDemanded() {
        return quantityDemanded;
    }
}
