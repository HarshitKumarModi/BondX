
package com.bondx.engine.schedule;

import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.CouponPeriod;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class CouponScheduleGenerator {

    public List<CouponPeriod> generateSchedule(BondTerms terms) {

        Objects.requireNonNull(terms, "Bond terms are required");

        int paymentsPerYear =
                terms.getCouponFrequency().getPaymentsPerYear();

        int monthsPerPeriod = 12 / paymentsPerYear;

        LocalDate issueDate = terms.getIssueDate();
        LocalDate periodEnd = terms.getMaturityDate();

        List<CouponPeriod> periods = new ArrayList<>();

        while (periodEnd.isAfter(issueDate)) {

            LocalDate periodStart =
                    periodEnd.minusMonths(monthsPerPeriod);

            // Handle the initial stub period.
            if (periodStart.isBefore(issueDate)) {
                periodStart = issueDate;
            }

            periods.add(new CouponPeriod(periodStart, periodEnd));

            periodEnd = periodStart;
        }

        // The generation process works backwards.
        // Reverse to return chronological order.
        Collections.reverse(periods);

        return Collections.unmodifiableList(periods);
    }
}
