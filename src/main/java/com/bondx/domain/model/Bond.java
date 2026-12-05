
package com.bondx.domain.model;

import java.util.Objects;

public class Bond {

    private final String bondId;
    private final String issuer;
    private final String currency;
    private final BondTerms terms;

    public Bond(
            String bondId,
            String issuer,
            String currency,
            BondTerms terms) {

        this.bondId = Objects.requireNonNull(bondId, "Bond ID is required").trim();
        this.issuer = Objects.requireNonNull(issuer, "Issuer is required").trim();
        this.currency = Objects.requireNonNull(currency, "Currency is required").trim();
        this.terms = Objects.requireNonNull(terms, "Bond terms are required");

        validate();
    }

    private void validate() {

        if (bondId.isBlank()) {
            throw new IllegalArgumentException("Bond ID cannot be empty");
        }

        if (issuer.isBlank()) {
            throw new IllegalArgumentException("Issuer cannot be empty");
        }

        if (!currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                    "Currency must be a valid three-letter uppercase code"
            );
        }
    }

    public String getBondId() {
        return bondId;
    }

    public String getIssuer() {
        return issuer;
    }

    public String getCurrency() {
        return currency;
    }

    public BondTerms getTerms() {
        return terms;
    }
}
