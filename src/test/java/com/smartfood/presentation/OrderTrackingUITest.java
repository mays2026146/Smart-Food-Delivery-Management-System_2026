
package com.smartfood.presentation;

import com.smartfood.domain.Order;
import com.smartfood.persistence.OrderRepository;
import org.junit.jupiter.api.Test;

import javax.swing.JFrame;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class OrderTrackingUITest {

    @Test
    void shouldExtendJFrameAndBeFinal() {
        assertTrue(JFrame.class.isAssignableFrom(OrderTrackingUI.class));
        assertTrue(Modifier.isFinal(OrderTrackingUI.class.getModifiers()));
    }

    @Test
    void constructorShouldHaveExpectedParameters() throws Exception {
        Constructor<OrderTrackingUI> constructor =
                OrderTrackingUI.class.getConstructor(
                        Order.class,
                        OrderRepository.class
                );

        assertTrue(Modifier.isPublic(constructor.getModifiers()));
    }

    @Test
    void refreshMethodShouldExistAndBePrivate() throws Exception {
        Method method =
                OrderTrackingUI.class.getDeclaredMethod("refresh");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void driverDetailsMethodShouldExistAndReturnString() throws Exception {
        Method method =
                OrderTrackingUI.class.getDeclaredMethod("driverDetails");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(String.class, method.getReturnType());
    }

    @Test
    void classShouldBeLoadable() {
        assertNotNull(OrderTrackingUI.class);
    }
}
