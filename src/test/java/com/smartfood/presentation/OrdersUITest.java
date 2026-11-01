
package com.smartfood.presentation;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class OrdersUITest {

    @Test
    void classCanBeLoaded() {
        assertNotNull(OrdersUI.class);
    }

    @Test
    void constructorHasExpectedParameters() throws Exception {
        Constructor<?> constructor = OrdersUI.class.getConstructor(
                com.smartfood.domain.User.class,
                com.smartfood.application.OrderService.class,
                com.smartfood.persistence.OrderRepository.class
        );

        assertNotNull(constructor);
    }

    @Test
    void refreshRowsMethodExists() throws Exception {
        Method method =
                OrdersUI.class.getDeclaredMethod("refreshRows");

        assertNotNull(method);
    }

    @Test
    void selectedOrderMethodExists() throws Exception {
        Method method =
                OrdersUI.class.getDeclaredMethod("selectedOrder");

        assertNotNull(method);
    }

    @Test
    void confirmReceivedMethodExists() throws Exception {
        Method method =
                OrdersUI.class.getDeclaredMethod("confirmReceived");

        assertNotNull(method);
    }

    @Test
    void updateStatusMethodHasExpectedParameters() throws Exception {
        Method method = OrdersUI.class.getDeclaredMethod(
                "updateStatus",
                com.smartfood.domain.OrderStatus.class,
                String.class
        );

        assertNotNull(method);
    }
}
