
package com.bondx.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public class DurationResult {

    private final BigDecimal macaulayDuration;
    private final BigDecimal modifiedDuration;

    public DurationResult(
            BigDecimal macaulayDuration,
            BigDecimal modifiedDuration) {

        this.macaulayDuration =
                Objects.requireNonNull(macaulayDuration);

        this.modifiedDuration =
                Objects.requireNonNull(modifiedDuration);
    }

    public BigDecimal getMacaulayDuration() {
        return macaulayDuration;
    }

    public BigDecimal getModifiedDuration() {
        return modifiedDuration;
    }
}
