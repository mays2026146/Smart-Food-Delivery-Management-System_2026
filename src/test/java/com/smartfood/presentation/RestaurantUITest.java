
package com.smartfood.presentation;

import com.smartfood.domain.User;
import org.junit.jupiter.api.Test;

import javax.swing.JFrame;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class RestaurantUITest {

    @Test
    void restaurantUIShouldExtendJFrame() {
        assertTrue(JFrame.class.isAssignableFrom(RestaurantUI.class));
    }

    @Test
    void defaultConstructorShouldExist() throws Exception {
        Constructor<RestaurantUI> constructor =
                RestaurantUI.class.getConstructor();

        assertTrue(Modifier.isPublic(constructor.getModifiers()));
    }

    @Test
    void customerConstructorShouldExist() throws Exception {
        Constructor<RestaurantUI> constructor =
                RestaurantUI.class.getConstructor(User.class);

        assertTrue(Modifier.isPublic(constructor.getModifiers()));
    }

    @Test
    void buildUIMethodShouldExist() throws Exception {
        Method method =
                RestaurantUI.class.getDeclaredMethod("buildUI");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void createCardMethodShouldExist() throws Exception {
        Method method = RestaurantUI.class.getDeclaredMethod(
                "createCard",
                com.smartfood.domain.Restaurant.class
        );

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(javax.swing.JPanel.class, method.getReturnType());
    }
}
