
package com.bondx.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class CashFlow {

    private final LocalDate paymentDate;
    private final BigDecimal couponAmount;
    private final BigDecimal principalAmount;

    public CashFlow(
            LocalDate paymentDate,
            BigDecimal couponAmount,
            BigDecimal principalAmount) {

        this.paymentDate = Objects.requireNonNull(
                paymentDate, "Payment date is required");

        this.couponAmount = Objects.requireNonNull(
                couponAmount, "Coupon amount is required");

        this.principalAmount = Objects.requireNonNull(
                principalAmount, "Principal amount is required");

        validate();
    }

    private void validate() {

        if (couponAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Coupon amount cannot be negative");
        }

        if (principalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Principal amount cannot be negative");
        }

        if (couponAmount.add(principalAmount)
                .compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException(
                    "Cash flow must contain a payment");
        }
    }

    public BigDecimal getTotalAmount() {
        return couponAmount.add(principalAmount);
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public BigDecimal getCouponAmount() {
        return couponAmount;
    }

    public BigDecimal getPrincipalAmount() {
        return principalAmount;
    }
}
