
package com.smartfood.strategy;

/**
 * Applies a 20% discount to the normal delivery fee.
 */
public class PromotionalPricingStrategy implements DeliveryPricingStrategy {

    private static final double DISCOUNT_RATE = 0.20;
    private static final double BASE_FEE = 5.00;
    private static final double FEE_PER_KILOMETRE = 1.50;

    /**
     * Calculates the promotional delivery fee.
     *
     * @param km delivery distance in kilometres
     * @return delivery fee after the 20% discount
     * @throws IllegalArgumentException if the distance is invalid
     */
    @Override
    public double calculate(double km) {
        NormalPricingStrategy.validate(km);

        double normalFee = BASE_FEE + (km * FEE_PER_KILOMETRE);
        double discountedFee = normalFee * (1.0 - DISCOUNT_RATE);

        return NormalPricingStrategy.round(
            Math.max(0.0, discountedFee)
        );
    }
}
