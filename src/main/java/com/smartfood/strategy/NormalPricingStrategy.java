
package com.smartfood.strategy;

/**
 * Calculates the normal delivery fee based on the delivery distance.
 *
 * <p>The fee consists of a base fee of 5.00 ILS plus 1.50 ILS
 * for each kilometre.</p>
 */
public class NormalPricingStrategy implements DeliveryPricingStrategy {

    private static final double BASE_FEE = 5.00;
    private static final double FEE_PER_KILOMETRE = 1.50;

    /**
     * Calculates the normal delivery fee.
     *
     * @param km delivery distance in kilometres
     * @return the rounded delivery fee in ILS
     * @throws IllegalArgumentException if the distance is negative,
     *         NaN, or infinite
     */
    @Override
    public double calculate(double km) {
        validate(km);
        return round(BASE_FEE + km * FEE_PER_KILOMETRE);
    }

    /**
     * Validates a delivery distance.
     *
     * @param km delivery distance in kilometres
     * @throws IllegalArgumentException if the distance is invalid
     */
    static void validate(double km) {
        if (!Double.isFinite(km) || km < 0) {
            throw new IllegalArgumentException(
                "Distance must be a finite, non-negative number."
            );
        }
    }

    /**
     * Rounds a monetary amount to two decimal places.
     *
     * @param amount amount to round
     * @return rounded amount
     */
    static double round(double amount) {
        if (!Double.isFinite(amount)) {
            throw new IllegalArgumentException(
                "Amount must be finite."
            );
        }

        return Math.round(amount * 100.0) / 100.0;
    }
}

