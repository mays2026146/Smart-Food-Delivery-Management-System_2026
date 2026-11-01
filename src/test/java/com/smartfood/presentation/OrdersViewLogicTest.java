package com.smartfood.presentation;

import com.smartfood.domain.Order;
import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrdersViewLogicTest {

    private Order createOrder(int orderId, int customerId) {
        Order order = mock(Order.class);
        User customer = mock(User.class);

        when(order.getId()).thenReturn(orderId);
        when(order.getCustomer()).thenReturn(customer);
        when(customer.getId()).thenReturn(customerId);

        return order;
    }

    @Test
    void managerShouldSeeAllOrdersSortedDescending() {
        Order first = createOrder(1, 10);
        Order second = createOrder(3, 20);
        Order third = createOrder(2, 10);

        List<Order> result = OrdersViewLogic.getVisibleOrders(
                List.of(first, second, third),
                UserRole.MANAGER,
                10
        );

        assertEquals(3, result.size());
        assertEquals(List.of(3, 2, 1),
                result.stream().map(Order::getId).toList());
    }

    @Test
    void customerShouldSeeOnlyTheirOrders() {
        Order ownOrder1 = createOrder(1, 10);
        Order otherOrder = createOrder(3, 20);
        Order ownOrder2 = createOrder(2, 10);

        List<Order> result = OrdersViewLogic.getVisibleOrders(
                List.of(ownOrder1, otherOrder, ownOrder2),
                UserRole.CUSTOMER,
                10
        );

        assertEquals(2, result.size());
        assertEquals(List.of(2, 1),
                result.stream().map(Order::getId).toList());
    }

    @Test
    void shouldReturnEmptyListWhenCustomerHasNoOrders() {
        Order order = createOrder(1, 20);

        List<Order> result = OrdersViewLogic.getVisibleOrders(
                List.of(order),
                UserRole.CUSTOMER,
                10
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectNullOrders() {
        assertThrows(IllegalArgumentException.class,
                () -> OrdersViewLogic.getVisibleOrders(
                        null, UserRole.MANAGER, 10));
    }

    @Test
    void shouldRejectNullRole() {
        assertThrows(IllegalArgumentException.class,
                () -> OrdersViewLogic.getVisibleOrders(
                        List.of(), null, 10));
    }
}