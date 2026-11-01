
package com.smartfood.presentation;

import com.smartfood.application.OrderLifecycleService;
import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import com.smartfood.persistence.OrderRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderStatusControllerTest {

    private OrderLifecycleService lifecycleService;
    private OrderRepository repository;
    private OrderStatusController controller;

    @BeforeEach
    void setUp() {
        lifecycleService = mock(OrderLifecycleService.class);
        repository = mock(OrderRepository.class);
        controller = new OrderStatusController(lifecycleService, repository);
    }

    @Test
    void constructorRejectsNullLifecycleService() {
        assertThrows(NullPointerException.class,
                () -> new OrderStatusController(null, repository));
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(NullPointerException.class,
                () -> new OrderStatusController(lifecycleService, null));
    }

    @Test
    void changeStatusRejectsNullOrder() {
        assertThrows(NullPointerException.class,
                () -> controller.changeStatus(null, OrderStatus.CONFIRMED));

        verifyNoInteractions(lifecycleService, repository);
    }

    @Test
    void changeStatusRejectsNullStatus() {
        Order order = mock(Order.class);

        assertThrows(NullPointerException.class,
                () -> controller.changeStatus(order, null));

        verifyNoInteractions(lifecycleService, repository);
    }

    @Test
    void changeStatusCallsLifecycleAndSavesOrder() {
        Order order = mock(Order.class);

        when(repository.save(order)).thenReturn(order);

        Order result = controller.changeStatus(order, OrderStatus.CONFIRMED);

        assertSame(order, result);
        verify(lifecycleService).changeStatus(order, OrderStatus.CONFIRMED);
        verify(repository).save(order);
    }

    @Test
    void changeStatusDoesNotSaveWhenLifecycleFails() {
        Order order = mock(Order.class);

        doThrow(new IllegalStateException("Invalid transition"))
                .when(lifecycleService)
                .changeStatus(order, OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class,
                () -> controller.changeStatus(order, OrderStatus.DELIVERED));

        verify(repository, never()).save(any());
    }
}
