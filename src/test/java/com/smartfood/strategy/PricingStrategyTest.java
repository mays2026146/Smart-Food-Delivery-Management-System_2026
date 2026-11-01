
package com.smartfood.strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PricingStrategyTest {

    @Test
    void normalPricingUsesDistance() {
        assertEquals(12.5,
                new NormalPricingStrategy().calculate(5), 0.001);
    }

    @Test
    void normalPricingSupportsZeroDistance() {
        assertEquals(5.0,
                new NormalPricingStrategy().calculate(0), 0.001);
    }

    @Test
    void normalPricingRoundsCorrectly() {
        assertEquals(5.15,
                new NormalPricingStrategy().calculate(0.1), 0.001);
    }

    @Test
    void negativeDistanceRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new NormalPricingStrategy().calculate(-1));
    }

    @Test
    void nanDistanceRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new NormalPricingStrategy().calculate(Double.NaN));
    }

    @Test
    void infiniteDistanceRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new NormalPricingStrategy().calculate(
                        Double.POSITIVE_INFINITY));
    }

    @Test
    void negativeInfiniteDistanceRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new NormalPricingStrategy().calculate(
                        Double.NEGATIVE_INFINITY));
    }

    @Test
    void peakHourAddsThirtyFivePercent() {
        assertEquals(16.88,
                new PeakHourPricingStrategy().calculate(5), 0.01);
    }

    @Test
    void expressAddsFlatFee() {
        assertEquals(20.5,
                new ExpressPricingStrategy().calculate(5), 0.001);
    }

    @Test
    void promotionDiscountsTwentyPercent() {
        assertEquals(10,
                new PromotionalPricingStrategy().calculate(5), 0.001);
    }
}
