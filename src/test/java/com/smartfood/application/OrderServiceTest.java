package com.smartfood.application;

import com.smartfood.domain.DeliveryAddress;
import com.smartfood.domain.MenuItem;
import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import com.smartfood.domain.Restaurant;
import com.smartfood.domain.User;
import com.smartfood.domain.UserRole;
import com.smartfood.exception.OrderValidationException;
import com.smartfood.persistence.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Sprint 2 order operations.
 */
class OrderServiceTest {

    private OrderService orderService;
    private User customer;
    private Restaurant restaurant;
    private MenuItem pizza;
    private MenuItem unavailableItem;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(new OrderRepository());
        customer = new User(1, "customer", "1234", UserRole.CUSTOMER);
        restaurant = new Restaurant(1, "Pizza House", true,
                "Nablus", 20.0);

        pizza = new MenuItem(1, "Margherita Pizza", 25.0, true);
        unavailableItem = new MenuItem(2, "Mushroom Pizza", 28.0, false);

        restaurant.addMenuItem(pizza);
        restaurant.addMenuItem(unavailableItem);
    }

    @Test
    void validOrderShouldBeCreatedAsPendingWithCorrectTotal()
            throws Exception {
        Map<MenuItem, Integer> items = new LinkedHashMap<>();
        items.put(pizza, 2);

        Order order = orderService.placeOrder(
                customer,
                restaurant,
                items,
                new DeliveryAddress("Nablus", "University Street")
        );

        assertNotNull(order);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(50.0, order.getTotal());
    }

    @Test
    void unavailableItemShouldBeRejected() {
        Map<MenuItem, Integer> items = Map.of(unavailableItem, 1);

        assertThrows(OrderValidationException.class, () ->
                orderService.placeOrder(
                        customer,
                        restaurant,
                        items,
                        new DeliveryAddress("Nablus", "University Street")
                )
        );
    }

    @Test
    void emptyOrderShouldBeRejected() {
        assertThrows(OrderValidationException.class, () ->
                orderService.placeOrder(
                        customer,
                        restaurant,
                        Map.of(),
                        new DeliveryAddress("Nablus", "University Street")
                )
        );
    }

    @Test
    void invalidQuantityShouldBeRejected() {
        Map<MenuItem, Integer> items = Map.of(pizza, 0);

        assertThrows(OrderValidationException.class, () ->
                orderService.placeOrder(
                        customer,
                        restaurant,
                        items,
                        new DeliveryAddress("Nablus", "University Street")
                )
        );
    }

@Test
void nullCustomerShouldBeRejected() {
    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(
                    null, restaurant, Map.of(pizza, 1),
                    new DeliveryAddress("Nablus", "University Street")));
}

@Test
void nullRestaurantShouldBeRejected() {
    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(
                    customer, null, Map.of(pizza, 1),
                    new DeliveryAddress("Nablus", "University Street")));
}

@Test
void closedRestaurantShouldBeRejected() {
    Restaurant closed = new Restaurant(
            3, "Closed Restaurant", false, "Nablus", 0.0);

    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(
                    customer, closed, Map.of(pizza, 1),
                    new DeliveryAddress("Nablus", "University Street")));
}

@Test
void nullRequestedItemsShouldBeRejected() {
    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(
                    customer, restaurant, null,
                    new DeliveryAddress("Nablus", "University Street")));
}

@Test
void nullMenuItemShouldBeRejected() {
    Map<MenuItem, Integer> items = new java.util.HashMap<>();
    items.put(null, 1);

    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(
                    customer, restaurant, items,
                    new DeliveryAddress("Nablus", "University Street")));
}

@Test
void itemFromAnotherRestaurantShouldBeRejected() {
    MenuItem foreignItem = new MenuItem(99, "Other Pizza", 25.0, true);

    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(
                    customer, restaurant, Map.of(foreignItem, 1),
                    new DeliveryAddress("Nablus", "University Street")));
}

@Test
void nullQuantityShouldBeRejected() {
    Map<MenuItem, Integer> items = new java.util.HashMap<>();
    items.put(pizza, null);

    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(
                    customer, restaurant, items,
                    new DeliveryAddress("Nablus", "University Street")));
}

@Test
void nullAddressShouldBeRejected() {
    assertThrows(OrderValidationException.class, () ->
            orderService.placeOrder(customer, restaurant, Map.of(pizza, 1), null));
}

@Test
void missingOrderShouldBeRejectedWhenFindingOrCancelling() {
    assertThrows(OrderValidationException.class,
            () -> orderService.findOrder(-999));

    assertThrows(OrderValidationException.class,
            () -> orderService.cancelOrder(-999));
}

    @Test
    void restaurantOutsideDeliveryZoneShouldBeRejected() {
        Map<MenuItem, Integer> items = Map.of(pizza, 1);

        assertThrows(OrderValidationException.class, () ->
                orderService.placeOrder(
                        customer,
                        restaurant,
                        items,
                        new DeliveryAddress("Ramallah", "Main Street")
                )
        );
    }

    @Test
    void orderBelowMinimumValueShouldBeRejected() {
        Restaurant expensiveMinimumRestaurant =
                new Restaurant(2, "Pizza House", true,
                        "Nablus", 30.0);
        expensiveMinimumRestaurant.addMenuItem(pizza);

        Map<MenuItem, Integer> items = Map.of(pizza, 1);

        assertThrows(OrderValidationException.class, () ->
                orderService.placeOrder(
                        customer,
                        expensiveMinimumRestaurant,
                        items,
                        new DeliveryAddress("Nablus", "University Street")
                )
        );
    }

    @Test
    void invalidDeliveryAddressShouldBeRejected() {
        Map<MenuItem, Integer> items = Map.of(pizza, 1);

        assertThrows(OrderValidationException.class, () ->
                orderService.placeOrder(
                        customer,
                        restaurant,
                        items,
                        new DeliveryAddress("", "")
                )
        );
    }

    @Test
    void pendingOrderCanBeCancelled() throws Exception {
        Map<MenuItem, Integer> items = Map.of(pizza, 1);

        Order order = orderService.placeOrder(
                customer,
                restaurant,
                items,
                new DeliveryAddress("Nablus", "University Street")
        );

        orderService.cancelOrder(order.getId());

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void orderThatEnteredPreparationCannotBeCancelled() throws Exception {
        Map<MenuItem, Integer> items = Map.of(pizza, 1);

        Order order = orderService.placeOrder(
                customer,
                restaurant,
                items,
                new DeliveryAddress("Nablus", "University Street")
        );
        order.setStatus(OrderStatus.PREPARING);

        assertThrows(OrderValidationException.class, () ->
                orderService.cancelOrder(order.getId())
        );

        assertEquals(OrderStatus.PREPARING, order.getStatus());
    }
}
