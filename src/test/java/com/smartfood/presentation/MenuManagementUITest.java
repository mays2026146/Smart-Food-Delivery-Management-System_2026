
package com.smartfood.presentation;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class MenuManagementUITest {

    @Test
    void classCanBeLoadedWithoutOpeningWindow() {
        assertNotNull(MenuManagementUI.class);
    }

    @Test
    void constructorAcceptsRestaurantParameter() throws Exception {
        Constructor<?> constructor =
                MenuManagementUI.class.getConstructor(
                        com.smartfood.domain.Restaurant.class
                );

        assertNotNull(constructor);
    }

    @Test
    void saveChangesMethodExists() throws Exception {
        Method method =
                MenuManagementUI.class.getDeclaredMethod("saveChanges");

        assertNotNull(method);
    }

    @Test
    void addHeaderMethodExists() throws Exception {
        Method method =
                MenuManagementUI.class.getDeclaredMethod(
                        "addHeader",
                        javax.swing.JPanel.class,
                        java.awt.GridBagConstraints.class,
                        int.class,
                        String.class
                );

        assertNotNull(method);
    }
}
