package com.smartfood.notification;
import com.smartfood.domain.Order; import com.smartfood.domain.OrderStatus;
/** Observer notified after an order status changes. */
public interface OrderObserver { void onStatusChanged(Order order, OrderStatus previous, OrderStatus current); }
