
package com.smartfood.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void constructorAndGettersReturnCorrectValues() {
        User user = new User(10, "saba", "pass123", UserRole.CUSTOMER);

        assertEquals(10, user.getId());
        assertEquals("saba", user.getUsername());
        assertEquals("pass123", user.getPassword());
        assertEquals(UserRole.CUSTOMER, user.getRole());
    }

    @Test
    void checkPasswordReturnsTrueForCorrectPassword() {
        User user = new User(1, "customer", "1234", UserRole.CUSTOMER);

        assertTrue(user.checkPassword("1234"));
    }

    @Test
    void checkPasswordReturnsFalseForIncorrectPassword() {
        User user = new User(1, "customer", "1234", UserRole.CUSTOMER);

        assertFalse(user.checkPassword("wrong"));
    }

    @Test
    void toStringContainsUsernameAndRole() {
        User user = new User(1, "manager", "1234", UserRole.MANAGER);

        assertEquals("manager (MANAGER)", user.toString());
    }
}
