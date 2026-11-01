package com.smartfood.notification;
import com.smartfood.domain.Order; import com.smartfood.domain.OrderStatus;
/** Notification boundary; tests can replace this with a Mockito mock. */
public interface NotificationService { void notifyCustomer(Order order, String message); void notifyRestaurant(Order order, String message); void notifyDriver(Order order, String message); void notifyStatusChanged(Order order, OrderStatus previous, OrderStatus current); }
