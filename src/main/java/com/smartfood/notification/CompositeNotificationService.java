
package com.smartfood.notification;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;

public class CompositeNotificationService implements NotificationService {

    private final NotificationService console;
    private final EmailNotificationService email;

    public CompositeNotificationService(
            NotificationService console,
            EmailNotificationService email) {

        this.console = console;
        this.email = email;
    }

    @Override
    public void notifyCustomer(Order order, String message) {
        console.notifyCustomer(order, message);
        email.notifyCustomer(order, message);
        email.notifyManager(message);
    }

    @Override
    public void notifyRestaurant(Order order, String message) {
        console.notifyRestaurant(order, message);
    }

    @Override
    public void notifyDriver(Order order, String message) {
        console.notifyDriver(order, message);
    }

    @Override
    public void notifyStatusChanged(
            Order order,
            OrderStatus previous,
            OrderStatus current) {

        console.notifyStatusChanged(order, previous, current);
        email.notifyStatusChanged(order, previous, current);
    }
}
