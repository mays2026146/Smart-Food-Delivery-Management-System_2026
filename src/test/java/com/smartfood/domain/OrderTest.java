
package com.smartfood.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private Order createOrder() {
        User customer = new User(1, "customer", "1234", UserRole.CUSTOMER);
        Restaurant restaurant =
            new Restaurant(1, "Test Restaurant", true, "Nablus", 20.0);
        DeliveryAddress address =
            new DeliveryAddress("Nablus", "Test Street");

        return new Order(1, customer, restaurant, List.of(), address);
    }

    @Test
    void constructorInitializesOrder() {
        Order order = createOrder();

        assertEquals(1, order.getId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(OrderType.STANDARD, order.getOrderType());
        assertEquals(0.0, order.getTotal());
        assertEquals(0.0, order.getDeliveryFee());
        assertEquals(5.0, order.getDeliveryDistanceKm());
        assertEquals(0, order.getTotalItemCount());
    }

    @Test
    void setDeliveryFeeRoundsToTwoDecimalPlaces() {
        Order order = createOrder();

        order.setDeliveryFee(4.567);

        assertEquals(4.57, order.getDeliveryFee());
        assertEquals(4.57, order.getGrandTotal());
    }

    @Test
    void setDeliveryFeeRejectsInvalidValues() {
        Order order = createOrder();

        assertThrows(IllegalArgumentException.class,
            () -> order.setDeliveryFee(-1));
        assertThrows(IllegalArgumentException.class,
            () -> order.setDeliveryFee(Double.NaN));
        assertThrows(IllegalArgumentException.class,
            () -> order.setDeliveryFee(Double.POSITIVE_INFINITY));
    }

    @Test
    void setStatusUpdatesHistory() {
        Order order = createOrder();
        int initialSize = order.getStatusHistory().size();

        order.setStatus(OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertEquals(initialSize + 1, order.getStatusHistory().size());
    }

    @Test
    void settingSameStatusDoesNotAddHistoryEntry() {
        Order order = createOrder();
        int initialSize = order.getStatusHistory().size();

        order.setStatus(OrderStatus.PENDING);

        assertEquals(initialSize, order.getStatusHistory().size());
    }

    @Test
    void setStatusRejectsNull() {
        Order order = createOrder();

        assertThrows(IllegalArgumentException.class,
            () -> order.setStatus(null));
    }

    @Test
    void cancelPendingOrder() {
        Order order = createOrder();

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void cancellingNonPendingOrderFails() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CONFIRMED);

        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void statusHistoryCannotBeModifiedExternally() {
        Order order = createOrder();

        assertThrows(UnsupportedOperationException.class,
            () -> order.getStatusHistory().clear());
    }

    @Test
    void itemsCannotBeModifiedExternally() {
        Order order = createOrder();

        assertThrows(UnsupportedOperationException.class,
            () -> order.getItems().clear());
    }

    @Test
    void toStringContainsOrderInformation() {
        Order order = createOrder();

        assertTrue(order.toString().contains("Order #1"));
        assertTrue(order.toString().contains("STANDARD"));
        assertTrue(order.toString().contains("PENDING"));
    }
}
