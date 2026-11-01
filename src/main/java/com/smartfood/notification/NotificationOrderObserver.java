package com.smartfood.notification;

import com.smartfood.domain.Order;
import com.smartfood.domain.OrderStatus;
import java.util.Objects;

/** Bridges order lifecycle events to notifications without sending duplicate customer messages. */
public class NotificationOrderObserver implements OrderObserver {
    private final NotificationService notifications;
    public NotificationOrderObserver(NotificationService notifications) { this.notifications=Objects.requireNonNull(notifications); }
    @Override public void onStatusChanged(Order order, OrderStatus previous, OrderStatus current) {
        if (current == OrderStatus.OUT_FOR_DELIVERY) {
            notifications.notifyCustomer(order, "خرج طلبك للتوصيل وهو الآن في الطريق");
            notifications.notifyRestaurant(order, "حالة الطلب: " + previous + " → " + current);
        } else if (current == OrderStatus.DELIVERED) {
            notifications.notifyCustomer(order, "تم توصيل طلبك بنجاح");
            notifications.notifyRestaurant(order, "حالة الطلب: " + previous + " → " + current);
        } else {
            notifications.notifyStatusChanged(order, previous, current);
        }
    }
}
