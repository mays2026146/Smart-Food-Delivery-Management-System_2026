package com.smartfood.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OrderStatusHistoryTest {
    @Test void recordsStatusTransitionsInOrder() {
        Order order = new Order(77, new User(1, "customer", "1234", UserRole.CUSTOMER),
                new Restaurant(1, "Test Restaurant", true),
                List.of(new OrderItem(new MenuItem(1, "Meal", 25.0, true), 1)),
                new DeliveryAddress("Nablus", "Main Street"));
        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);
        assertEquals(3, order.getStatusHistory().size());
        assertEquals(OrderStatus.PENDING, order.getStatusHistory().get(0).getStatus());
        assertEquals(OrderStatus.CONFIRMED, order.getStatusHistory().get(1).getStatus());
        assertEquals(OrderStatus.PREPARING, order.getStatusHistory().get(2).getStatus());
        assertNotNull(order.getStatusHistory().get(2).getTimestamp());
    }
}
