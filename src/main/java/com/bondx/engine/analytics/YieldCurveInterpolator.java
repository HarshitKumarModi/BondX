
package com.bondx.engine.analytics;

import com.bondx.domain.model.YieldCurvePoint;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class YieldCurveInterpolator {

    private static final MathContext MC = MathContext.DECIMAL128;

    public BigDecimal interpolate(
            BigDecimal targetTenor,
            List<YieldCurvePoint> curvePoints) {

        Objects.requireNonNull(targetTenor);
        Objects.requireNonNull(curvePoints);

        if (targetTenor.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Target tenor must be positive");
        }

        if (curvePoints.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two curve points are required");
        }

        List<YieldCurvePoint> sortedPoints = curvePoints.stream()
                .peek(Objects::requireNonNull)
                .sorted(Comparator.comparing(
                        YieldCurvePoint::getTenorInYears))
                .toList();

        for (int i = 1; i < sortedPoints.size(); i++) {
            if (sortedPoints.get(i - 1).getTenorInYears()
                    .compareTo(sortedPoints.get(i).getTenorInYears()) == 0) {
                throw new IllegalArgumentException(
                        "Duplicate curve tenors are not allowed");
            }
        }

        YieldCurvePoint first = sortedPoints.get(0);
        YieldCurvePoint last = sortedPoints.get(
                sortedPoints.size() - 1);

        if (targetTenor.compareTo(first.getTenorInYears()) < 0
                || targetTenor.compareTo(last.getTenorInYears()) > 0) {
            throw new IllegalArgumentException(
                    "Target tenor is outside the supplied curve range");
        }

        for (YieldCurvePoint point : sortedPoints) {
            if (targetTenor.compareTo(point.getTenorInYears()) == 0) {
                return point.getAnnualYield();
            }
        }

        for (int i = 0; i < sortedPoints.size() - 1; i++) {

            YieldCurvePoint lower = sortedPoints.get(i);
            YieldCurvePoint upper = sortedPoints.get(i + 1);

            BigDecimal lowerTenor = lower.getTenorInYears();
            BigDecimal upperTenor = upper.getTenorInYears();

            if (targetTenor.compareTo(lowerTenor) > 0
                    && targetTenor.compareTo(upperTenor) < 0) {

                BigDecimal tenorDifference =
                        upperTenor.subtract(lowerTenor);

                BigDecimal yieldDifference =
                        upper.getAnnualYield()
                                .subtract(lower.getAnnualYield());

                BigDecimal weight = targetTenor
                        .subtract(lowerTenor)
                        .divide(tenorDifference, MC);

                return lower.getAnnualYield()
                        .add(yieldDifference.multiply(weight, MC), MC);
            }
        }

        throw new IllegalStateException(
                "Unable to interpolate yield");
    }
}
