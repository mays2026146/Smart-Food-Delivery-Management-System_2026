
package com.smartfood.domain;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class DeliveryPricingConfigTest {

    @Test
    void defaultValuesAreCorrect() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();

        assertEquals(5.0, config.getBaseFee());
        assertEquals(1.5, config.getPerKmFee());
        assertEquals(8.0, config.getExpressSurcharge());
        assertEquals(2.0, config.getScheduledSurcharge());
    }

    @Test
    void settersRoundValuesToTwoDecimalPlaces() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();

        config.setBaseFee(5.126);
        config.setPerKmFee(1.236);
        config.setExpressSurcharge(8.129);
        config.setScheduledSurcharge(2.555);

        assertEquals(5.13, config.getBaseFee());
        assertEquals(1.24, config.getPerKmFee());
        assertEquals(8.13, config.getExpressSurcharge());
        assertEquals(2.56, config.getScheduledSurcharge());
    }

    @Test
    void settersRejectNegativeAndNonFiniteValues() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();

        assertThrows(IllegalArgumentException.class,
                () -> config.setBaseFee(-1));

        assertThrows(IllegalArgumentException.class,
                () -> config.setPerKmFee(Double.NaN));

        assertThrows(IllegalArgumentException.class,
                () -> config.setExpressSurcharge(Double.POSITIVE_INFINITY));

        assertThrows(IllegalArgumentException.class,
                () -> config.setScheduledSurcharge(Double.NEGATIVE_INFINITY));
    }

    @Test
    void calculateStandardFee() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();

        assertEquals(8.0,
                config.calculateFee(OrderType.STANDARD, 2), 0.001);
    }

    @Test
    void calculateExpressFee() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();

        assertEquals(16.0,
                config.calculateFee(OrderType.EXPRESS, 2), 0.001);
    }

    @Test
    void calculateScheduledFee() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();

        assertEquals(10.0,
                config.calculateFee(OrderType.SCHEDULED, 2), 0.001);
    }

    @Test
    void calculateFeeRoundsToTwoDecimals() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();
        config.setBaseFee(5.0);
        config.setPerKmFee(1.33);

        assertEquals(8.99,
                config.calculateFee(OrderType.STANDARD, 3), 0.001);
    }

    @Test
    void calculateFeeRejectsInvalidInputs() {
        DeliveryPricingConfig config = new DeliveryPricingConfig();

        assertThrows(IllegalArgumentException.class,
                () -> config.calculateFee(null, 2));

        assertThrows(IllegalArgumentException.class,
                () -> config.calculateFee(OrderType.STANDARD, -1));

        assertThrows(IllegalArgumentException.class,
                () -> config.calculateFee(OrderType.STANDARD, Double.NaN));

        assertThrows(IllegalArgumentException.class,
                () -> config.calculateFee(
                        OrderType.STANDARD, Double.POSITIVE_INFINITY));
    }

    @Test
    void saveAndLoadPreserveConfiguredValues() throws Exception {
        Path file = Path.of("data", "delivery-pricing.properties");
        Properties original = new Properties();
        boolean existed = Files.exists(file);

        if (existed) {
            try (var input = Files.newInputStream(file)) {
                original.load(input);
            }
        }

        try {
            DeliveryPricingConfig config = new DeliveryPricingConfig();

            config.setBaseFee(7.0);
            config.setPerKmFee(2.25);
            config.setExpressSurcharge(9.0);
            config.setScheduledSurcharge(3.0);
            config.save();

            DeliveryPricingConfig loaded = DeliveryPricingConfig.load();

            assertEquals(7.0, loaded.getBaseFee(), 0.001);
            assertEquals(2.25, loaded.getPerKmFee(), 0.001);
            assertEquals(9.0, loaded.getExpressSurcharge(), 0.001);
            assertEquals(3.0, loaded.getScheduledSurcharge(), 0.001);
        } finally {
            if (existed) {
                try (var output = Files.newOutputStream(file)) {
                    original.store(output, "Restored after unit test");
                }
            } else {
                Files.deleteIfExists(file);
            }
        }
    }

    @Test
    void loadCreatesFileWhenItDoesNotExist() throws Exception {
        Path file = Path.of("data", "delivery-pricing.properties");

        // Do not delete the real configuration file in this test.
        assertDoesNotThrow(() -> DeliveryPricingConfig.load());
        assertTrue(Files.exists(file));
    }
}
