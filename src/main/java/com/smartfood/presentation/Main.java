package com.smartfood.presentation;

import com.smartfood.application.AuthenticationService;
import com.smartfood.persistence.UserRepository;

import javax.swing.SwingUtilities;

/**
 * Entry point of the Smart Food Delivery System.
 */
public class Main {

    public static void main(String[] args) {
        UserRepository userRepository = new UserRepository();

        AuthenticationService authenticationService =
                new AuthenticationService(userRepository);

        SwingUtilities.invokeLater(() -> {
            LoginUI loginUI = new LoginUI(authenticationService);
            loginUI.setVisible(true);
        });
    }
}
