
package com.smartfood.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class OrderItemTest {

    @Test
    void constructorStoresMenuItemAndQuantity() {
        MenuItem item = new MenuItem(1, "Burger", 10.0, true);
        OrderItem orderItem = new OrderItem(item, 2);

        assertSame(item, orderItem.getMenuItem());
        assertEquals(2, orderItem.getQuantity());
    }

    @Test
    void getSubtotalMultipliesPriceByQuantity() {
        MenuItem item = new MenuItem(1, "Burger", 10.0, true);
        OrderItem orderItem = new OrderItem(item, 3);

        assertEquals(30.0, orderItem.getSubtotal(), 0.001);
    }

    @Test
    void getSubtotalSupportsZeroQuantity() {
        MenuItem item = new MenuItem(1, "Burger", 10.0, true);
        OrderItem orderItem = new OrderItem(item, 0);

        assertEquals(0.0, orderItem.getSubtotal(), 0.001);
    }

    @Test
    void getSubtotalSupportsFractionalPrice() {
        MenuItem item = new MenuItem(1, "Coffee", 2.50, true);
        OrderItem orderItem = new OrderItem(item, 4);

        assertEquals(10.0, orderItem.getSubtotal(), 0.001);
    }
}
