
package com.bondx.service;

import com.bondx.api.dto.request.PricingRequest;
import com.bondx.api.dto.response.PricingResponse;
import com.bondx.domain.model.BondTerms;
import com.bondx.domain.model.MarketData;
import com.bondx.domain.model.PricingResult;
import com.bondx.domain.model.DurationResult;
import com.bondx.engine.analytics.ConvexityCalculator;
import com.bondx.engine.analytics.DurationCalculator;
import com.bondx.engine.analytics.YtmCalculator;
import com.bondx.engine.pricing.BondPricingEngine;
import com.bondx.engine.schedule.CashFlowGenerator;
import com.bondx.engine.schedule.CouponScheduleGenerator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

@Service
public class PricingService {

    private final CouponScheduleGenerator scheduleGenerator =
            new CouponScheduleGenerator();

    private final CashFlowGenerator cashFlowGenerator =
            new CashFlowGenerator();

    private final BondPricingEngine pricingEngine =
            new BondPricingEngine();

    private final YtmCalculator ytmCalculator =
            new YtmCalculator();

    private final DurationCalculator durationCalculator =
            new DurationCalculator();

    private final ConvexityCalculator convexityCalculator =
            new ConvexityCalculator();

    public PricingResponse calculatePrice(PricingRequest request) {

        Objects.requireNonNull(request, "Pricing request cannot be null");

        validateDates(request);

        BondTerms terms = new BondTerms(
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.couponFrequency(),
                request.dayCountConvention()
        );

        MarketData marketData = new MarketData(
                request.settlementDate(),
                request.annualYield(),
                request.compoundingPeriodsPerYear()
        );

        var couponSchedule = scheduleGenerator.generateSchedule(terms);

        var cashFlows = cashFlowGenerator.generateCashFlows(
                terms,
                couponSchedule
        );

        PricingResult pricingResult =
                pricingEngine.calculateDirtyPrice(
                        terms,
                        marketData,
                        couponSchedule,
                        cashFlows
                );

        BigDecimal ytm = ytmCalculator.calculateYtm(
                terms,
                request.settlementDate(),
                cashFlows,
                pricingResult.getDirtyPrice(),
                request.compoundingPeriodsPerYear()
        );

        DurationResult durationResult =
                durationCalculator.calculateDuration(
                        terms,
                        marketData,
                        cashFlows
                );

        BigDecimal convexity =
                convexityCalculator.calculateConvexity(
                        terms,
                        marketData,
                        cashFlows
                );

        return new PricingResponse(
                request.bondId(),
                request.currency(),
                pricingResult.getDirtyPrice(),
                pricingResult.getAccruedInterest(),
                pricingResult.getCleanPrice(),
                ytm,
                durationResult.getMacaulayDuration(),
                durationResult.getModifiedDuration(),
                convexity
        );
    }

    private void validateDates(PricingRequest request) {

        if (!request.issueDate().isBefore(request.maturityDate())) {
            throw new IllegalArgumentException(
                    "Issue date must be before maturity date"
            );
        }

        if (request.settlementDate().isBefore(request.issueDate())
                || !request.settlementDate()
                        .isBefore(request.maturityDate())) {
            throw new IllegalArgumentException(
                    "Settlement date must be within the bond's life"
            );
        }
    }
}
