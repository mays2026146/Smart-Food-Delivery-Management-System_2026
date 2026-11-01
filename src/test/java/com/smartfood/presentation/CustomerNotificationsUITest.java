
package com.smartfood.presentation;

import com.smartfood.domain.User;
import org.junit.jupiter.api.Test;

import javax.swing.JFrame;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class CustomerNotificationsUITest {

    @Test
    void shouldExtendJFrame() {
        assertTrue(
                JFrame.class.isAssignableFrom(
                        CustomerNotificationsUI.class
                )
        );
    }

    @Test
    void constructorShouldBePublic() throws Exception {
        Constructor<CustomerNotificationsUI> constructor =
                CustomerNotificationsUI.class.getConstructor(User.class);

        assertTrue(Modifier.isPublic(constructor.getModifiers()));
    }

    @Test
    void buildUIMethodShouldBePrivate() throws Exception {
        Method method =
                CustomerNotificationsUI.class.getDeclaredMethod("buildUI");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void refreshRowsMethodShouldBePrivate() throws Exception {
        Method method =
                CustomerNotificationsUI.class.getDeclaredMethod("refreshRows");

        assertTrue(Modifier.isPrivate(method.getModifiers()));
        assertEquals(void.class, method.getReturnType());
    }

    @Test
    void classShouldBeLoadable() {
        assertNotNull(CustomerNotificationsUI.class);
    }
}
