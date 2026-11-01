
package com.smartfood.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MenuItemTest {

    @Test
    void constructorAndGettersReturnCorrectValues() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        assertEquals(1, item.getId());
        assertEquals("Pizza", item.getName());
        assertEquals(25.0, item.getPrice());
        assertTrue(item.isAvailable());
    }

    @Test
    void setPriceUpdatesPrice() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        item.setPrice(30.5);

        assertEquals(30.5, item.getPrice());
    }

    @Test
    void setPriceAcceptsZero() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        item.setPrice(0.0);

        assertEquals(0.0, item.getPrice());
    }

    @Test
    void setPriceRejectsNegativeValue() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        assertThrows(IllegalArgumentException.class,
                () -> item.setPrice(-1.0));
    }

    @Test
    void setPriceRejectsNan() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        assertThrows(IllegalArgumentException.class,
                () -> item.setPrice(Double.NaN));
    }

    @Test
    void setPriceRejectsInfinity() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        assertThrows(IllegalArgumentException.class,
                () -> item.setPrice(Double.POSITIVE_INFINITY));
    }

    @Test
    void setAvailableUpdatesAvailability() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        item.setAvailable(false);
        assertFalse(item.isAvailable());

        item.setAvailable(true);
        assertTrue(item.isAvailable());
    }

    @Test
    void toStringReturnsNameAndFormattedPrice() {
        MenuItem item = new MenuItem(1, "Pizza", 25.0, true);

        assertEquals("Pizza - 25.00 ILS", item.toString());
    }

    @Test
    void toStringFormatsDecimalPrice() {
        MenuItem item = new MenuItem(1, "Burger", 12.5, true);

        assertEquals("Burger - 12.50 ILS", item.toString());
    }
}
