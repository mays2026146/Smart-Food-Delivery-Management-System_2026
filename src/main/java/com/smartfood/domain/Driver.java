
package com.smartfood.domain;

import java.io.Serializable;

/**
 * Represents a delivery driver in the Smart Food Delivery Management System.
 *
 * <p>Each driver has a vehicle type, location distance, estimated delivery
 * time, availability status, order capacity, and maximum delivery distance.
 * Electric vehicle drivers also have a battery percentage that determines
 * whether they can complete a delivery.</p>
 *
 * <p>This class validates driver information during construction and provides
 * methods to check whether a driver can deliver an order based on distance,
 * item count, and battery range.</p>
 *
 * @author SmartFoodDelivery Team
 * @version 1.0
 */
public class Driver implements Serializable {

    /**
     * Serialization version identifier used when saving and restoring
     * driver objects.
     */
    private static final long serialVersionUID = 2181666637380000734L;

    /** Unique identifier of the driver. */
    private final String id;

    /** Full name of the driver. */
    private final String name;

    /** Vehicle type used by the driver. */
    private final DriverType type;

    /** Distance from the restaurant, measured in kilometres. */
    private final double distanceFromRestaurantKm;

    /** Estimated delivery time in minutes. */
    private final double estimatedMinutes;

    /** Current availability status of the driver; initially available. */
    private DriverStatus status = DriverStatus.AVAILABLE;

    /**
     * Remaining battery percentage for an electric vehicle.
     * Non-electric drivers use a value of 100%.
     */
    private double batteryPercent;

    /** Maximum number of items the driver can carry in one order. */
    private final int maxOrderItems;

    /** Maximum permitted delivery distance in kilometres. */
    private double maxDeliveryDistanceKm;

    /**
     * Creates a driver using the default battery, order capacity, and
     * maximum delivery distance for the specified vehicle type.
     *
     * @param id unique driver identifier
     * @param name driver's name
     * @param type vehicle type
     * @param distanceFromRestaurantKm distance from the restaurant in kilometres
     * @param estimatedMinutes estimated delivery time in minutes
     */
    public Driver(String id, String name, DriverType type,
                  double distanceFromRestaurantKm, double estimatedMinutes) {
        this(id, name, type, distanceFromRestaurantKm, estimatedMinutes,
                100.0, defaultCapacity(type), defaultMaxDistance(type));
    }

    /**
     * Creates a driver with a specified battery percentage and order capacity,
     * using the default maximum delivery distance for the vehicle type.
     *
     * @param id unique driver identifier
     * @param name driver's name
     * @param type vehicle type
     * @param distanceFromRestaurantKm distance from the restaurant in kilometres
     * @param estimatedMinutes estimated delivery time in minutes
     * @param batteryPercent battery percentage, from 0 to 100
     * @param maxOrderItems maximum number of items per order
     */
    public Driver(String id, String name, DriverType type,
                  double distanceFromRestaurantKm, double estimatedMinutes,
                  double batteryPercent, int maxOrderItems) {
        this(id, name, type, distanceFromRestaurantKm, estimatedMinutes,
                batteryPercent, maxOrderItems, defaultMaxDistance(type));
    }

    /**
     * Creates a driver with explicitly specified vehicle capabilities.
     *
     * @param id unique driver identifier
     * @param name driver's name
     * @param type vehicle type
     * @param distanceFromRestaurantKm distance from the restaurant in kilometres
     * @param estimatedMinutes estimated delivery time in minutes
     * @param batteryPercent battery percentage, from 0 to 100
     * @param maxOrderItems maximum number of items per order
     * @param maxDeliveryDistanceKm maximum delivery distance in kilometres
     * @throws IllegalArgumentException if required values are invalid
     */
    public Driver(String id, String name, DriverType type,
                  double distanceFromRestaurantKm, double estimatedMinutes,
                  double batteryPercent, int maxOrderItems,
                  double maxDeliveryDistanceKm) {

        if (id == null || id.trim().isEmpty()
                || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Driver id and name are required");
        }

        if (type == null) {
            throw new IllegalArgumentException("Driver type is required");
        }

        if (!Double.isFinite(distanceFromRestaurantKm)
                || distanceFromRestaurantKm < 0
                || !Double.isFinite(estimatedMinutes)
                || estimatedMinutes < 0) {
            throw new IllegalArgumentException(
                    "Distance and time cannot be negative");
        }

        if (!Double.isFinite(batteryPercent)
                || batteryPercent < 0 || batteryPercent > 100) {
            throw new IllegalArgumentException(
                    "Battery must be between 0 and 100");
        }

        if (maxOrderItems < 1) {
            throw new IllegalArgumentException(
                    "Capacity must be at least one item");
        }

        if (!Double.isFinite(maxDeliveryDistanceKm)
                || maxDeliveryDistanceKm <= 0) {
            throw new IllegalArgumentException(
                    "Maximum delivery distance must be positive");
        }

        this.id = id;
        this.name = name;
        this.type = type;
        this.distanceFromRestaurantKm = distanceFromRestaurantKm;
        this.estimatedMinutes = estimatedMinutes;
        this.batteryPercent = type == DriverType.ELECTRIC_VEHICLE
                ? batteryPercent : 100.0;
        this.maxOrderItems = maxOrderItems;
        this.maxDeliveryDistanceKm = maxDeliveryDistanceKm;
    }

    /**
     * Returns the default maximum delivery distance for a vehicle type.
     *
     * @param type vehicle type
     * @return maximum distance in kilometres
     */
    private static double defaultMaxDistance(DriverType type) {
        if (type == DriverType.BICYCLE) return 5.0;
        if (type == DriverType.MOTORCYCLE) return 20.0;
        if (type == DriverType.CAR) return 100.0;
        return 35.0;
    }

    /**
     * Returns the default order capacity for a vehicle type.
     *
     * @param type vehicle type
     * @return maximum number of items
     */
    private static int defaultCapacity(DriverType type) {
        if (type == DriverType.BICYCLE) return 5;
        if (type == DriverType.MOTORCYCLE) return 10;
        if (type == DriverType.CAR) return 50;
        return 20;
    }

    /**
     * Returns the driver's unique identifier.
     *
     * @return the driver's unique identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the driver's full name.
     *
     * @return the driver's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the vehicle type used by this driver.
     *
     * @return the driver's vehicle type
     */
    public DriverType getType() {
        return type;
    }

    /**
     * Returns the distance from the restaurant.
     *
     * @return distance in kilometres
     */
    public double getDistanceFromRestaurantKm() {
        return distanceFromRestaurantKm;
    }

    /**
     * Returns the estimated delivery time.
     *
     * @return estimated time in minutes
     */
    public double getEstimatedMinutes() {
        return estimatedMinutes;
    }

    /**
     * Returns the current availability status of the driver.
     *
     * @return the driver's current status
     */
    public DriverStatus getStatus() {
        return status;
    }

    /**
     * Updates the driver's availability status.
     *
     * @param status new driver status
     * @throws IllegalArgumentException if status is null
     */
    public void setStatus(DriverStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Driver status is required");
        }
        this.status = status;
    }

    /**
     * Returns the current battery level.
     *
     * @return battery percentage from 0 to 100
     */
    public double getBatteryPercent() {
        return batteryPercent;
    }

    /**
     * Updates the driver's battery percentage.
     *
     * @param value new battery percentage, from 0 to 100
     * @throws IllegalArgumentException if the value is outside the valid range
     */
    public void setBatteryPercent(double value) {
        if (!Double.isFinite(value) || value < 0 || value > 100) {
            throw new IllegalArgumentException(
                    "Battery must be between 0 and 100");
        }
        batteryPercent = value;
    }

    /**
     * Returns the maximum number of items the driver can carry.
     *
     * @return maximum order item count
     */
    public int getMaxOrderItems() {
        return maxOrderItems;
    }

    /**
     * Returns the maximum delivery distance for this driver.
     *
     * @return maximum distance in kilometres
     */
    public double getMaxDeliveryDistanceKm() {
        return maxDeliveryDistanceKm > 0
                ? maxDeliveryDistanceKm : defaultMaxDistance(type);
    }

    /**
     * Checks whether the driver can complete a delivery within the driver's
     * distance, capacity, and battery constraints.
     *
     * <p>For electric vehicles, the model requires two battery percentage
     * points per kilometre plus a 10% reserve.</p>
     *
     * @param distanceKm delivery distance in kilometres
     * @param itemCount number of items in the order
     * @return {@code true} if the driver can deliver the order;
     *         {@code false} otherwise
     */
    public boolean canDeliver(double distanceKm, int itemCount) {
        if (!Double.isFinite(distanceKm)
                || distanceKm < 0
                || itemCount < 1
                || itemCount > maxOrderItems) {
            return false;
        }

        if (distanceKm > getMaxDeliveryDistanceKm()) {
            return false;
        }

        // Model EV energy use at 2 percentage points per kilometre,
        // retaining a 10% reserve.
        if (type == DriverType.ELECTRIC_VEHICLE
                && batteryPercent < distanceKm * 2.0 + 10.0) {
            return false;
        }

        return true;
    }
}
