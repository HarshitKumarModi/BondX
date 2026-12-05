
package com.bondx.api.dto.response;

import java.math.BigDecimal;

public record PricingResponse(

        String bondId,

        String currency,

        BigDecimal dirtyPrice,

        BigDecimal accruedInterest,

        BigDecimal cleanPrice,

        BigDecimal yieldToMaturity,

        BigDecimal macaulayDuration,

        BigDecimal modifiedDuration,

        BigDecimal convexity

) {
}
