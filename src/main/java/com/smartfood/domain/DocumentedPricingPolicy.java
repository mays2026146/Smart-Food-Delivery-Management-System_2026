package com.smartfood.domain;

/**
 * Immutable, documented snapshot of the pricing values used by the demo.
 * This class is intentionally fully documented as the project's Javadoc example.
 */
public final class DocumentedPricingPolicy {
    /** Fixed base delivery fee in ILS. */
    private final double baseFee;
    /** Variable delivery fee in ILS per kilometer. */
    private final double perKilometerFee;
    /** Express surcharge in ILS. */
    private final double expressSurcharge;

    /**
     * Creates a pricing policy after validating that all fees are non-negative.
     * @param baseFee fixed fee in ILS
     * @param perKilometerFee fee per kilometer in ILS
     * @param expressSurcharge express surcharge in ILS
     */
    public DocumentedPricingPolicy(double baseFee, double perKilometerFee, double expressSurcharge) {
        if (baseFee < 0 || perKilometerFee < 0 || expressSurcharge < 0) {
            throw new IllegalArgumentException("Pricing values cannot be negative");
        }
        this.baseFee = baseFee;
        this.perKilometerFee = perKilometerFee;
        this.expressSurcharge = expressSurcharge;
    }

    /** @return fixed base fee in ILS */
    public double getBaseFee() { return baseFee; }

    /** @return variable fee per kilometer in ILS */
    public double getPerKilometerFee() { return perKilometerFee; }

    /** @return express surcharge in ILS */
    public double getExpressSurcharge() { return expressSurcharge; }

    /**
     * Calculates the fee for a delivery route.
     * @param distanceKm non-negative route distance in kilometers
     * @param express whether the order is express
     * @return delivery fee rounded to two decimal places
     */
    public double calculateDeliveryFee(double distanceKm, boolean express) {
        if (!Double.isFinite(distanceKm) || distanceKm < 0) {
            throw new IllegalArgumentException("Distance must be a non-negative number");
        }
        double total = baseFee + distanceKm * perKilometerFee + (express ? expressSurcharge : 0);
        return Math.round(total * 100.0) / 100.0;
    }
}
