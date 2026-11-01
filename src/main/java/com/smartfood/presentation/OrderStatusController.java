
package com.smartfood.presentation;

import com.smartfood.application.OrderLifecycleService;
import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import com.smartfood.persistence.OrderRepository;

import java.util.Objects;

public class OrderStatusController {

    private final OrderLifecycleService lifecycleService;
    private final OrderRepository repository;

    public OrderStatusController(
            OrderLifecycleService lifecycleService,
            OrderRepository repository) {
        this.lifecycleService = Objects.requireNonNull(lifecycleService);
        this.repository = Objects.requireNonNull(repository);
    }

    public Order changeStatus(Order order, OrderStatus status) {
        Objects.requireNonNull(order, "Order is required");
        Objects.requireNonNull(status, "Status is required");

        lifecycleService.changeStatus(order, status);
        return repository.save(order);
    }
}
