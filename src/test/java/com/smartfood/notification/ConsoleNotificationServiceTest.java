
package com.smartfood.notification;
import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;
import com.smartfood.domain.Restaurant;
import com.smartfood.domain.DeliveryAddress;
import java.util.List;
import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleNotificationServiceTest {

private Order createOrder() {
    User customer = new User(1, "customer", "1234", UserRole.CUSTOMER);

    Restaurant restaurant =
        new Restaurant(1, "Test Restaurant", true, "Nablus", 20.0);

    DeliveryAddress address =
        new DeliveryAddress("Nablus", "Test Street");

    return new Order(1, customer, restaurant, List.of(), address);
}

    @TempDir
    Path tempDir;

    @Test
    void notifyRestaurantPrintsNotification() {
        ConsoleNotificationService service = new ConsoleNotificationService();
        Order order = createOrder();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));
            service.notifyRestaurant(order, "Order received");
        } finally {
            System.setOut(original);
        }

        assertTrue(output.toString().contains("[Restaurant notification]"));
        assertTrue(output.toString().contains("Order received"));
    }

    @Test
    void notifyDriverPrintsNotification() {
        ConsoleNotificationService service = new ConsoleNotificationService();
        Order order = createOrder();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));
            service.notifyDriver(order, "Driver assigned");
        } finally {
            System.setOut(original);
        }

        assertTrue(output.toString().contains("[Driver notification]"));
        assertTrue(output.toString().contains("Driver assigned"));
    }

    @Test
    void notifyStatusChangedPublishesToCustomerAndRestaurant() {
        ConsoleNotificationService service = new ConsoleNotificationService();
        Order order = createOrder();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));
            service.notifyStatusChanged(
                order, OrderStatus.PENDING, OrderStatus.CONFIRMED);
        } finally {
            System.setOut(original);
        }

        String text = output.toString();
        assertTrue(text.contains("[Customer notification]"));
        assertTrue(text.contains("[Restaurant notification]"));
        assertTrue(text.contains("تغيرت حالة الطلب"));
    }

    @Test
    void notifyCustomerPrintsNotification() {
        ConsoleNotificationService service = new ConsoleNotificationService();
        Order order = createOrder();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));
            service.notifyCustomer(order, "تحديث السائق");
        } finally {
            System.setOut(original);
        }

        assertTrue(output.toString().contains("[Customer notification]"));
        assertTrue(output.toString().contains("تحديث السائق"));
    }
}
