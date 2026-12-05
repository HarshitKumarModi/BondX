package com.bondx.domain.enums;

public enum CouponFrequency {

    ANNUAL(1),
    SEMI_ANNUAL(2),
    QUARTERLY(4),
    MONTHLY(12);

    private final int paymentsPerYear;

    CouponFrequency(int paymentsPerYear) {
        this.paymentsPerYear = paymentsPerYear;
    }

    public int getPaymentsPerYear() {
        return paymentsPerYear;
    }
}