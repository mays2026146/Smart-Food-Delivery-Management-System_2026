
package com.smartfood.presentation;

import com.smartfood.domain.User;
import com.smartfood.persistence.DriverRepository;
import com.smartfood.persistence.DriverAssignmentRepository;
import org.junit.jupiter.api.Test;

import javax.swing.JFrame;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class DriverManagementUITest {

    @Test
    void shouldExtendJFrame() {
        assertTrue(
                JFrame.class.isAssignableFrom(DriverManagementUI.class)
        );
    }

    @Test
    void shouldHaveTwoPublicConstructors() {
        assertDoesNotThrow(() ->
                DriverManagementUI.class.getConstructor(
                        User.class,
                        DriverRepository.class
                )
        );

        assertDoesNotThrow(() ->
                DriverManagementUI.class.getConstructor(
                        User.class,
                        DriverRepository.class,
                        DriverAssignmentRepository.class
                )
        );
    }

    @Test
    void refreshMethodShouldExist() throws Exception {
        Method method =
                DriverManagementUI.class.getDeclaredMethod("refresh");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void arabicTypeMethodShouldExist() throws Exception {
        Method method =
                DriverManagementUI.class.getDeclaredMethod(
                        "arabicType",
                        com.smartfood.domain.DriverType.class
                );

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(String.class, method.getReturnType());
    }

    @Test
    void selectedMethodShouldExist() throws Exception {
        Method method =
                DriverManagementUI.class.getDeclaredMethod("selected");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(
                com.smartfood.domain.Driver.class,
                method.getReturnType()
        );
    }

    @Test
    void classShouldBeLoadable() {
        assertNotNull(DriverManagementUI.class);
    }
}
