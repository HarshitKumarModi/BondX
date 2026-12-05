
package com.bondx.engine;

import com.bondx.domain.model.DemandObservation;
import com.bondx.engine.analytics.DemandElasticityCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemandElasticityCalculatorTest {

    private final DemandElasticityCalculator calculator =
            new DemandElasticityCalculator();

    @Test
    void shouldCalculateNegativeDemandElasticity() {

        List<DemandObservation> observations = List.of(
                observation("100", "1000"),
                observation("200", "500"),
                observation("400", "250")
        );

        BigDecimal elasticity =
                calculator.calculateElasticity(observations);

        assertTrue(elasticity.signum() < 0);

        assertEquals(
                -1.0,
                elasticity.doubleValue(),
                1.0e-10
        );
    }

    @Test
    void shouldCalculatePositiveElasticityWhenDemandIncreasesWithPrice() {

        List<DemandObservation> observations = List.of(
                observation("100", "100"),
                observation("200", "200"),
                observation("400", "400")
        );

        BigDecimal elasticity =
                calculator.calculateElasticity(observations);

        assertEquals(
                1.0,
                elasticity.doubleValue(),
                1.0e-10
        );
    }

    @Test
    void shouldRejectInsufficientObservations() {

        List<DemandObservation> observations = List.of(
                observation("100", "1000")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateElasticity(observations)
        );
    }

    @Test
    void shouldRejectObservationsWithNoPriceVariation() {

        List<DemandObservation> observations = List.of(
                observation("100", "1000"),
                observation("100", "800"),
                observation("100", "600")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateElasticity(observations)
        );
    }

    private DemandObservation observation(
            String price,
            String quantity) {

        return new DemandObservation(
                new BigDecimal(price),
                new BigDecimal(quantity)
        );
    }
}
