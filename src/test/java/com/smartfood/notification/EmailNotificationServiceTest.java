
package com.smartfood.notification;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailNotificationServiceTest {

    private EmailService emailService;
    private EmailNotificationService notificationService;
    private Order order;

    @BeforeEach
    void setUp() {
        emailService = mock(EmailService.class);
        order = mock(Order.class);

        notificationService = new EmailNotificationService(
                emailService,
                "customer@example.com",
                "manager@example.com"
        );
    }

    @Test
    void constructorShouldRejectNullEmailService() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new EmailNotificationService(
                        null,
                        "customer@example.com",
                        "manager@example.com"
                )
        );
    }

    @Test
    void notifyCustomerShouldSendEmailToCustomer() {
        String message = "Your order is ready";

        notificationService.notifyCustomer(order, message);

        verify(emailService).sendEmail(
                "customer@example.com",
                "Smart Food - Order Update",
                message
        );
    }

    @Test
    void notifyRestaurantShouldNotSendEmail() {
        notificationService.notifyRestaurant(order, "Restaurant update");

        verifyNoInteractions(emailService);
    }

    @Test
    void notifyDriverShouldNotSendEmail() {
        notificationService.notifyDriver(order, "Driver update");

        verifyNoInteractions(emailService);
    }

    @Test
    void notifyStatusChangedShouldSendEmailsToCustomerAndManager() {
        when(order.getId()).thenReturn(123);

        OrderStatus previous = OrderStatus.values()[0];
        OrderStatus current = OrderStatus.values()[1];

        notificationService.notifyStatusChanged(
                order,
                previous,
                current
        );

        String expectedMessage =
                "Order #123"
                + "\nPrevious status: " + previous
                + "\nNew status: " + current;

        verify(emailService).sendEmail(
                "customer@example.com",
                "Your Order Status Changed",
                expectedMessage
        );

        verify(emailService).sendEmail(
                "manager@example.com",
                "Smart Food - Order Status Update",
                expectedMessage
        );
    }

    @Test
    void notifyManagerShouldSendEmailToManager() {
        String message = "A new order was created";

        notificationService.notifyManager(message);

        verify(emailService).sendEmail(
                "manager@example.com",
                "Smart Food - Order Update",
                message
        );
    }

    @Test
    void sendShouldNotSendEmailWhenRecipientIsNull() {
        notificationService.send(null, "Subject", "Message");

        verifyNoInteractions(emailService);
    }

    @Test
    void sendShouldNotSendEmailWhenRecipientIsBlank() {
        notificationService.send("   ", "Subject", "Message");

        verifyNoInteractions(emailService);
    }

    @Test
    void sendShouldSendEmailWhenRecipientIsValid() {
        notificationService.send(
                "test@example.com",
                "Test Subject",
                "Test Message"
        );

        verify(emailService).sendEmail(
                "test@example.com",
                "Test Subject",
                "Test Message"
        );
    }
}
