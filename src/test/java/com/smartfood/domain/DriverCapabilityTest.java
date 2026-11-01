
package com.smartfood.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DriverCapabilityTest {

    @Test
    void electricVehicleRequiresEnoughBatteryAndReserve() {
        Driver d = new Driver("EV1", "EV",
                DriverType.ELECTRIC_VEHICLE, 1, 10, 50, 20);

        assertTrue(d.canDeliver(20, 1));
        assertFalse(d.canDeliver(21, 1));
    }

    @Test
    void driverCapacityIsEnforced() {
        Driver d = new Driver("B1", "Bike",
                DriverType.BICYCLE, 1, 10, 100, 2);

        assertTrue(d.canDeliver(3, 2));
        assertFalse(d.canDeliver(3, 3));
    }

    @Test
    void electricBatteryMustBeInRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new Driver("EV", "EV",
                        DriverType.ELECTRIC_VEHICLE, 1, 5, 120, 20));
    }

    @Test
    void driverIdAndNameAreRequired() {
        assertThrows(IllegalArgumentException.class,
                () -> new Driver(null, "Bike", DriverType.BICYCLE, 1, 5));

        assertThrows(IllegalArgumentException.class,
                () -> new Driver("B1", " ", DriverType.BICYCLE, 1, 5));
    }

    @Test
    void driverTypeIsRequired() {
        assertThrows(IllegalArgumentException.class,
                () -> new Driver("D1", "Driver", null, 1, 5));
    }

    @Test
    void negativeDistanceAndTimeAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Driver("D1", "Driver",
                        DriverType.CAR, -1, 5));

        assertThrows(IllegalArgumentException.class,
                () -> new Driver("D1", "Driver",
                        DriverType.CAR, 1, -5));
    }

    @Test
    void invalidCapacityAndMaximumDistanceAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Driver("D1", "Driver",
                        DriverType.CAR, 1, 5, 100, 0));

        assertThrows(IllegalArgumentException.class,
                () -> new Driver("D1", "Driver",
                        DriverType.CAR, 1, 5, 100, 10, 0));
    }

    @Test
    void eachDriverTypeHasExpectedDefaultLimits() {
        Driver bicycle = new Driver("B1", "Bike",
                DriverType.BICYCLE, 1, 5);
        Driver motorcycle = new Driver("M1", "Motorcycle",
                DriverType.MOTORCYCLE, 1, 5);
        Driver car = new Driver("C1", "Car",
                DriverType.CAR, 1, 5);
        Driver ev = new Driver("E1", "EV",
                DriverType.ELECTRIC_VEHICLE, 1, 5);

        assertEquals(5.0, bicycle.getMaxDeliveryDistanceKm());
        assertEquals(20.0, motorcycle.getMaxDeliveryDistanceKm());
        assertEquals(100.0, car.getMaxDeliveryDistanceKm());
        assertEquals(35.0, ev.getMaxDeliveryDistanceKm());

        assertEquals(5, bicycle.getMaxOrderItems());
        assertEquals(10, motorcycle.getMaxOrderItems());
        assertEquals(50, car.getMaxOrderItems());
        assertEquals(20, ev.getMaxOrderItems());
    }

    @Test
    void deliveryRejectsInvalidDistanceAndItemCount() {
        Driver d = new Driver("C1", "Car",
                DriverType.CAR, 1, 5);

        assertFalse(d.canDeliver(-1, 1));
        assertFalse(d.canDeliver(Double.NaN, 1));
        assertFalse(d.canDeliver(1, 0));
        assertFalse(d.canDeliver(1, 51));
        assertFalse(d.canDeliver(101, 1));
        assertTrue(d.canDeliver(100, 1));
    }

    @Test
    void driverStatusAndBatteryCanBeUpdated() {
        Driver d = new Driver("E1", "EV",
                DriverType.ELECTRIC_VEHICLE, 1, 5, 50, 20);

        d.setStatus(DriverStatus.BUSY);
        assertEquals(DriverStatus.BUSY, d.getStatus());

        d.setBatteryPercent(80);
        assertEquals(80, d.getBatteryPercent());

        assertThrows(IllegalArgumentException.class,
                () -> d.setStatus(null));

        assertThrows(IllegalArgumentException.class,
                () -> d.setBatteryPercent(101));

        assertThrows(IllegalArgumentException.class,
                () -> d.setBatteryPercent(Double.NaN));
    }
}
