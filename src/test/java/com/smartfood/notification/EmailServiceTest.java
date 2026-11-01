
package com.smartfood.notification;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailServiceTest {

    @Test
    void constructorShouldRejectNullUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new EmailService(null, "password")
        );
    }

    @Test
    void constructorShouldRejectBlankUsername() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new EmailService("   ", "password")
        );
    }

    @Test
    void constructorShouldRejectNullPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new EmailService("user@gmail.com", null)
        );
    }

    @Test
    void constructorShouldRejectBlankPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new EmailService("user@gmail.com", "   ")
        );
    }

    @Test
    void constructorShouldAcceptValidCredentials() {
        assertDoesNotThrow(
                () -> new EmailService("user@gmail.com", "password")
        );
    }

    @Test
    void sendEmailShouldRejectNullRecipient() {
        EmailService service =
                new EmailService("user@gmail.com", "password");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.sendEmail(null, "Subject", "Message")
        );
    }

    @Test
    void sendEmailShouldRejectBlankRecipient() {
        EmailService service =
                new EmailService("user@gmail.com", "password");

        assertThrows(
                IllegalArgumentException.class,
                () -> service.sendEmail("   ", "Subject", "Message")
        );
    }

    @Test
    void sendEmailShouldSendMessageSuccessfully() {
        EmailService service =
                new EmailService("user@gmail.com", "password");

        try (MockedStatic<Transport> transportMock =
                     mockStatic(Transport.class)) {

            assertDoesNotThrow(() ->
                    service.sendEmail(
                            "customer@gmail.com",
                            "Test Subject",
                            "Test Message"
                    )
            );

            transportMock.verify(
                    () -> Transport.send(any(Message.class)),
                    times(1)
            );
        }
    }

    @Test
    void sendEmailShouldThrowRuntimeExceptionWhenSendingFails() {
        EmailService service =
                new EmailService("user@gmail.com", "password");

        try (MockedStatic<Transport> transportMock =
                     mockStatic(Transport.class)) {

            transportMock.when(
                    () -> Transport.send(any(Message.class))
            ).thenThrow(new MessagingException("SMTP error"));

            RuntimeException exception = assertThrows(
                    RuntimeException.class,
                    () -> service.sendEmail(
                            "customer@gmail.com",
                            "Test Subject",
                            "Test Message"
                    )
            );

            assertEquals("Failed to send email", exception.getMessage());
            assertInstanceOf(MessagingException.class, exception.getCause());
        }
    }
}
