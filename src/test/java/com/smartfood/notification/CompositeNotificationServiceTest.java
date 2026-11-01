
package com.smartfood.notification;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class CompositeNotificationServiceTest {

    private NotificationService console;
    private EmailNotificationService email;
    private CompositeNotificationService composite;
    private Order order;

    @BeforeEach
    void setUp() {
        console = mock(NotificationService.class);
        email = mock(EmailNotificationService.class);
        order = mock(Order.class);

        composite = new CompositeNotificationService(console, email);
    }

    @Test
    void notifyCustomerShouldNotifyConsoleEmailAndManager() {
        String message = "Your order has been placed";

        composite.notifyCustomer(order, message);

        verify(console).notifyCustomer(order, message);
        verify(email).notifyCustomer(order, message);
        verify(email).notifyManager(message);
    }

    @Test
    void notifyRestaurantShouldNotifyConsoleOnly() {
        String message = "New order received";

        composite.notifyRestaurant(order, message);

        verify(console).notifyRestaurant(order, message);
        verifyNoInteractions(email);
    }

    @Test
    void notifyDriverShouldNotifyConsoleOnly() {
        String message = "New delivery assigned";

        composite.notifyDriver(order, message);

        verify(console).notifyDriver(order, message);
        verifyNoInteractions(email);
    }

    @Test
    void notifyStatusChangedShouldNotifyConsoleAndEmail() {
        OrderStatus previous = OrderStatus.values()[0];
        OrderStatus current = OrderStatus.values()[1];

        composite.notifyStatusChanged(order, previous, current);

        verify(console).notifyStatusChanged(order, previous, current);
        verify(email).notifyStatusChanged(order, previous, current);
    }
}
