package com.smartfood.application;

import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;
import com.smartfood.exception.AuthenticationException;
import com.smartfood.persistence.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AuthenticationService.
 */
class AuthenticationServiceTest {

    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService =
                new AuthenticationService(new UserRepository());
    }

    @Test
    void validCustomerCredentialsShouldLogin() throws Exception {
        User user = authenticationService.login("customer", "1234");

        assertNotNull(user);
        assertEquals(UserRole.CUSTOMER, user.getRole());
    }

    @Test
    void validManagerCredentialsShouldLogin() throws Exception {
        User user = authenticationService.login("manager", "1234");

        assertNotNull(user);
        assertEquals(UserRole.MANAGER, user.getRole());
    }

    @Test
    void invalidPasswordShouldBeRejected() {
        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login("customer", "wrongPassword")
        );
    }

    @Test
    void invalidUsernameShouldBeRejected() {
        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login("unknownUser", "1234")
        );
    }

    @Test
    void emptyUsernameShouldBeRejected() {
        assertThrows(
                AuthenticationException.class,
                () -> authenticationService.login("", "1234")
        );
    }

@Test
void nullUsernameShouldBeRejected() {
    assertThrows(AuthenticationException.class,
            () -> authenticationService.login(null, "1234"));
}

@Test
void nullPasswordShouldBeRejected() {
    assertThrows(AuthenticationException.class,
            () -> authenticationService.login("customer", null));
}

@Test
void blankUsernameShouldBeRejected() {
    assertThrows(AuthenticationException.class,
            () -> authenticationService.login("   ", "1234"));
}

@Test
void blankPasswordShouldBeRejected() {
    assertThrows(AuthenticationException.class,
            () -> authenticationService.login("customer", "   "));
}

}
