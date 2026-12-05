
package com.bondx.domain.model;

import com.bondx.domain.enums.CouponFrequency;
import com.bondx.domain.enums.DayCountConvention;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class BondTerms {

    private final BigDecimal faceValue;
    private final BigDecimal couponRate;
    private final LocalDate issueDate;
    private final LocalDate maturityDate;
    private final CouponFrequency couponFrequency;
    private final DayCountConvention dayCountConvention;

    public BondTerms(
            BigDecimal faceValue,
            BigDecimal couponRate,
            LocalDate issueDate,
            LocalDate maturityDate,
            CouponFrequency couponFrequency,
            DayCountConvention dayCountConvention) {

        this.faceValue = Objects.requireNonNull(faceValue, "Face value is required");
        this.couponRate = Objects.requireNonNull(couponRate, "Coupon rate is required");
        this.issueDate = Objects.requireNonNull(issueDate, "Issue date is required");
        this.maturityDate = Objects.requireNonNull(maturityDate, "Maturity date is required");
        this.couponFrequency = Objects.requireNonNull(couponFrequency, "Coupon frequency is required");
        this.dayCountConvention = Objects.requireNonNull(dayCountConvention, "Day count convention is required");

        validate();
    }

    private void validate() {

        if (faceValue.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Face value must be greater than zero");
        }

        if (couponRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Coupon rate cannot be negative");
        }

        if (!issueDate.isBefore(maturityDate)) {
            throw new IllegalArgumentException("Issue date must be before maturity date");
        }
    }

    public BigDecimal getFaceValue() {
        return faceValue;
    }

    public BigDecimal getCouponRate() {
        return couponRate;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public CouponFrequency getCouponFrequency() {
        return couponFrequency;
    }

    public DayCountConvention getDayCountConvention() {
        return dayCountConvention;
    }
}
