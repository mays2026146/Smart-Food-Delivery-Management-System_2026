
package com.smartfood.presentation;

import com.smartfood.domain.*;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class OrderTrackingFormatterTest {

    private Order createOrder() {
        User customer = new User(
                1, "saba", "password", UserRole.CUSTOMER
        );

        Restaurant restaurant = new Restaurant(
                1, "Test Restaurant", true, "Nablus", 5.0
        );

        DeliveryAddress address =
                new DeliveryAddress("Nablus", "Main Street");

        return new Order(
                1, customer, restaurant,
                Collections.emptyList(), address
        );
    }

    @Test
    void timelineContainsInitialPendingStatus() {
        Order order = createOrder();

        String timeline =
                OrderTrackingFormatter.formatTimeline(order);

        assertTrue(timeline.contains("مراحل الطلب"));
        assertTrue(timeline.contains("تم إنشاء الطلب"));
    }

    @Test
    void timelineContainsUpdatedStatusAndNote() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CONFIRMED);

        String timeline =
                OrderTrackingFormatter.formatTimeline(order);

        assertTrue(timeline.contains("تم تحديث حالة الطلب"));
        assertTrue(timeline.contains("202"));
    }

    @Test
    void cancelledOrderShowsCancellationMessage() {
        Order order = createOrder();
        order.cancel();

        String timeline =
                OrderTrackingFormatter.formatTimeline(order);

        assertTrue(timeline.contains("تم إلغاء الطلب."));
    }

    @Test
    void timelineContainsMultipleStatusEvents() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);

        String timeline =
                OrderTrackingFormatter.formatTimeline(order);

        assertTrue(timeline.contains("مراحل الطلب"));
        assertTrue(timeline.contains("تم إنشاء الطلب"));
        assertTrue(timeline.contains("تم تحديث حالة الطلب"));
    }
}
