package com.smartfood.application;

import com.smartfood.domain.User;
import com.smartfood.exception.AuthenticationException;
import com.smartfood.persistence.UserRepository;

/**
 * Handles authentication operations for customers and managers.
 */
public class AuthenticationService {

    private final UserRepository userRepository;

    /**
     * Creates an authentication service.
     *
     * @param userRepository repository used to find users
     */
    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Authenticates a user using username and password.
     *
     * @param username username entered by the user
     * @param password password entered by the user
     * @return authenticated user
     * @throws AuthenticationException if credentials are invalid
     */
    public User login(String username, String password)
            throws AuthenticationException {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new AuthenticationException(
                    "Username and password are required.");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException(
                        "Invalid username or password."));

        if (!user.checkPassword(password)) {
            throw new AuthenticationException(
                    "Invalid username or password.");
        }

        return user;
    }
}
