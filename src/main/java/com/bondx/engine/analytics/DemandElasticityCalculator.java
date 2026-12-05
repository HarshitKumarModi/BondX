
package com.bondx.engine.analytics;

import com.bondx.domain.model.DemandObservation;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class DemandElasticityCalculator {

    public BigDecimal calculateElasticity(
            List<DemandObservation> observations) {

        Objects.requireNonNull(observations);

        if (observations.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two observations are required");
        }

        int count = observations.size();

        double sumX = 0.0;
        double sumY = 0.0;
        double sumXY = 0.0;
        double sumXSquare = 0.0;

        for (DemandObservation observation : observations) {

            Objects.requireNonNull(observation);

            double x = StrictMath.log(
                    observation.getBondPrice().doubleValue());

            double y = StrictMath.log(
                    observation.getQuantityDemanded().doubleValue());

            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXSquare += x * x;
        }

        double denominator =
                count * sumXSquare - sumX * sumX;

        if (Math.abs(denominator) < 1.0e-12) {
            throw new IllegalArgumentException(
                    "Bond prices must contain variation");
        }

        double elasticity =
                (count * sumXY - sumX * sumY) / denominator;

        if (!Double.isFinite(elasticity)) {
            throw new ArithmeticException(
                    "Invalid elasticity result");
        }

        return BigDecimal.valueOf(elasticity);
    }
}
