
package com.bondx.api.dto.request;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PricingRequest(

        @NotBlank(message = "Bond ID is required")
        String bondId,

        @NotBlank(message = "Issuer is required")
        String issuer,

        @NotBlank(message = "Currency is required")
        String currency,

        @NotNull(message = "Face value is required")
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal faceValue,

        @NotNull(message = "Coupon rate is required")
        @DecimalMin(value = "0.0")
        BigDecimal couponRate,

        @NotNull(message = "Issue date is required")
        LocalDate issueDate,

        @NotNull(message = "Maturity date is required")
        LocalDate maturityDate,

        @NotNull(message = "Coupon frequency is required")
        CouponFrequency couponFrequency,

        @NotNull(message = "Day count convention is required")
        DayCountConvention dayCountConvention,

        @NotNull(message = "Settlement date is required")
        LocalDate settlementDate,

        @NotNull(message = "Annual yield is required")
        BigDecimal annualYield,

        @Min(value = 1, message = "Compounding frequency must be positive")
        int compoundingPeriodsPerYear

) {
}
