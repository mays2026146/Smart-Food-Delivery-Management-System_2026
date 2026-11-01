package com.smartfood;

import com.smartfood.application.AuthenticationService;
import com.smartfood.persistence.UserRepository;
import java.nio.file.Path;
import com.smartfood.presentation.LoginUI;

import javax.swing.SwingUtilities;

/**
 * Main entry point for the Smart Food Delivery Management System.
 *
 * <p>Run this class as a Java Application from Eclipse.</p>
 */
public class SmartFoodDeliveryApp {

    /**
     * Starts the Smart Food Delivery application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        UserRepository userRepository = new UserRepository(Path.of("data", "users.dat"));
        AuthenticationService authenticationService =
                new AuthenticationService(userRepository);

        SwingUtilities.invokeLater(() -> {
            LoginUI loginUI = new LoginUI(authenticationService);
            loginUI.setVisible(true);
        });
    }
}
