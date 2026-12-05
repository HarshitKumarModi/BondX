
package com.bondx.engine;

import com.bondx.domain.model.YieldCurvePoint;
import com.bondx.engine.analytics.YieldCurveInterpolator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class YieldCurveInterpolatorTest {

    private final YieldCurveInterpolator interpolator =
            new YieldCurveInterpolator();

    @Test
    void shouldInterpolateBetweenTwoCurvePoints() {

        List<YieldCurvePoint> curve = List.of(
                point("1", "0.05"),
                point("2", "0.06"),
                point("3", "0.07")
        );

        BigDecimal result = interpolator.interpolate(
                new BigDecimal("1.5"),
                curve
        );

        assertEquals(
                0,
                new BigDecimal("0.055").compareTo(result)
        );
    }

    @Test
    void shouldReturnExactYieldForExistingTenor() {

        List<YieldCurvePoint> curve = List.of(
                point("1", "0.05"),
                point("2", "0.06"),
                point("3", "0.07")
        );

        BigDecimal result = interpolator.interpolate(
                new BigDecimal("2"),
                curve
        );

        assertEquals(
                0,
                new BigDecimal("0.06").compareTo(result)
        );
    }

    @Test
    void shouldWorkWithUnsortedCurvePoints() {

        List<YieldCurvePoint> curve = List.of(
                point("3", "0.07"),
                point("1", "0.05"),
                point("2", "0.06")
        );

        BigDecimal result = interpolator.interpolate(
                new BigDecimal("1.5"),
                curve
        );

        assertEquals(
                0,
                new BigDecimal("0.055").compareTo(result)
        );
    }

    @Test
    void shouldRejectTenorOutsideCurveRange() {

        List<YieldCurvePoint> curve = List.of(
                point("1", "0.05"),
                point("2", "0.06")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> interpolator.interpolate(
                        new BigDecimal("3"),
                        curve
                )
        );
    }

    @Test
    void shouldRejectDuplicateTenors() {

        List<YieldCurvePoint> curve = List.of(
                point("1", "0.05"),
                point("1", "0.06")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> interpolator.interpolate(
                        new BigDecimal("1"),
                        curve
                )
        );
    }

    @Test
    void shouldRejectInsufficientCurvePoints() {

        assertThrows(
                IllegalArgumentException.class,
                () -> interpolator.interpolate(
                        new BigDecimal("1"),
                        List.of(point("1", "0.05"))
                )
        );
    }

    private YieldCurvePoint point(String tenor, String yield) {
        return new YieldCurvePoint(
                new BigDecimal(tenor),
                new BigDecimal(yield)
        );
    }
}
