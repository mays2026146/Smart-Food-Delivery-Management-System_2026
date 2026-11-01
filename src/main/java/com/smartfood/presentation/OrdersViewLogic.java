package com.smartfood.presentation;

import com.smartfood.domain.Order;
import com.smartfood.domain.UserRole;

import java.util.Comparator;
import java.util.List;

final class OrdersViewLogic {

    private OrdersViewLogic() {
    }

    static List<Order> getVisibleOrders(
            List<Order> orders,
            UserRole role,
            int userId) {

        if (orders == null || role == null) {
            throw new IllegalArgumentException(
                    "Orders and role must not be null");
        }

        return orders.stream()
                .filter(order ->
                        role == UserRole.MANAGER
                                || order.getCustomer().getId() == userId)
                .sorted(
                        Comparator.comparingInt(Order::getId).reversed()
                )
                .toList();
    }
}