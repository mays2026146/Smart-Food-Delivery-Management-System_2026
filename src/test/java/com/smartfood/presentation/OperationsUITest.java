
package com.smartfood.presentation;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import com.smartfood.domain.User;
import com.smartfood.domain.DeliveryPricingConfig;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class OperationsUITest {

    @Test
    void classShouldExtendJFrame() {
        assertTrue(
                javax.swing.JFrame.class.isAssignableFrom(OperationsUI.class)
        );
    }

    @Test
    void constructorShouldAcceptUser() throws Exception {
        Constructor<OperationsUI> constructor =
                OperationsUI.class.getConstructor(User.class);

        assertTrue(Modifier.isPublic(constructor.getModifiers()));
    }

    @Test
    void pricingStrategyMethodShouldExist() throws Exception {
        Method method =
                OperationsUI.class.getDeclaredMethod("pricingStrategy");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(
                com.smartfood.strategy.DeliveryPricingStrategy.class,
                method.getReturnType()
        );
    }

    @Test
    void selectedOrderMethodShouldExist() throws Exception {
        Method method =
                OperationsUI.class.getDeclaredMethod("selectedOrder");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(Order.class, method.getReturnType());
    }

    @Test
    void calculatePriceMethodShouldExist() throws Exception {
        Method method =
                OperationsUI.class.getDeclaredMethod("calculatePrice");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void changeStatusMethodShouldExist() throws Exception {
        Method method =
                OperationsUI.class.getDeclaredMethod("changeStatus");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void assignDriverMethodShouldExist() throws Exception {
        Method method =
                OperationsUI.class.getDeclaredMethod("assignDriver");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void releaseDriverMethodShouldExist() throws Exception {
        Method method =
                OperationsUI.class.getDeclaredMethod(
                        "releaseDriver", int.class
                );

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }
}
