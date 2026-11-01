
package com.smartfood.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DocumentedPricingPolicyTest {

    @Test
    void constructorStoresPricingValues() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(5.0, 1.5, 8.0);

        assertEquals(5.0, policy.getBaseFee());
        assertEquals(1.5, policy.getPerKilometerFee());
        assertEquals(8.0, policy.getExpressSurcharge());
    }

    @Test
    void calculatesNormalDeliveryFee() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(5.0, 1.5, 8.0);

        assertEquals(12.5, policy.calculateDeliveryFee(5.0, false));
    }

    @Test
    void calculatesExpressDeliveryFee() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(5.0, 1.5, 8.0);

        assertEquals(20.5, policy.calculateDeliveryFee(5.0, true));
    }

    @Test
    void roundsDeliveryFeeToTwoDecimalPlaces() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(1.0, 1.335, 0.0);

        assertEquals(5.01, policy.calculateDeliveryFee(3.0, false), 0.000001);
    }

    @Test
    void acceptsZeroDistance() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(5.0, 1.5, 8.0);

        assertEquals(5.0, policy.calculateDeliveryFee(0.0, false));
        assertEquals(13.0, policy.calculateDeliveryFee(0.0, true));
    }

    @Test
    void rejectsNegativeBaseFee() {
        assertThrows(IllegalArgumentException.class,
                () -> new DocumentedPricingPolicy(-1.0, 1.5, 8.0));
    }

    @Test
    void rejectsNegativePerKilometerFee() {
        assertThrows(IllegalArgumentException.class,
                () -> new DocumentedPricingPolicy(5.0, -1.0, 8.0));
    }

    @Test
    void rejectsNegativeExpressSurcharge() {
        assertThrows(IllegalArgumentException.class,
                () -> new DocumentedPricingPolicy(5.0, 1.5, -1.0));
    }

    @Test
    void rejectsNegativeDistance() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(5.0, 1.5, 8.0);

        assertThrows(IllegalArgumentException.class,
                () -> policy.calculateDeliveryFee(-1.0, false));
    }

    @Test
    void rejectsInfiniteDistance() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(5.0, 1.5, 8.0);

        assertThrows(IllegalArgumentException.class,
                () -> policy.calculateDeliveryFee(Double.POSITIVE_INFINITY, false));
    }

    @Test
    void rejectsNanDistance() {
        DocumentedPricingPolicy policy =
                new DocumentedPricingPolicy(5.0, 1.5, 8.0);

        assertThrows(IllegalArgumentException.class,
                () -> policy.calculateDeliveryFee(Double.NaN, false));
    }
}
