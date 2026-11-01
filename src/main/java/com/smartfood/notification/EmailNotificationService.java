
package com.smartfood.notification;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;

public class EmailNotificationService implements NotificationService {

    private final EmailService emailService;
    private final String customerEmail;
    private final String managerEmail;

    public EmailNotificationService(
            EmailService emailService,
            String customerEmail,
            String managerEmail) {

        if (emailService == null) {
            throw new IllegalArgumentException("EmailService is required");
        }

        this.emailService = emailService;
        this.customerEmail = customerEmail;
        this.managerEmail = managerEmail;
    }

    public static EmailNotificationService fromEnvironment() {

        String username = System.getenv("EMAIL_USERNAME");
        String password = System.getenv("EMAIL_PASSWORD");

        String customer = System.getenv("EMAIL_CUSTOMER");
        String manager = System.getenv("EMAIL_MANAGER");

        EmailService service = new EmailService(username, password);

        return new EmailNotificationService(service, customer, manager);
    }

    @Override
    public void notifyCustomer(Order order, String message) {
        send(customerEmail, "Smart Food - Order Update", message);
    }

    @Override
    public void notifyRestaurant(Order order, String message) {
        // Restaurant email is not used in this project.
    }

    @Override
    public void notifyDriver(Order order, String message) {
        // Driver email is not used in this project.
    }

    @Override
    public void notifyStatusChanged(
            Order order,
            OrderStatus previous,
            OrderStatus current) {

        String message = "Order #" + order.getId()
                + "\nPrevious status: " + previous
                + "\nNew status: " + current;

        send(customerEmail, "Your Order Status Changed", message);
        send(managerEmail, "Smart Food - Order Status Update", message);
    }

    public void notifyManager(String message) {
        send(managerEmail, "Smart Food - Order Update", message);
    }
    
    public void send(String recipient, String subject, String message) {
        if (recipient != null && !recipient.isBlank()) {
            emailService.sendEmail(recipient, subject, message);
        }
    }
    
}
