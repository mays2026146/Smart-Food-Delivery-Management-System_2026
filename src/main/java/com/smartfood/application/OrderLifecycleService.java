package com.smartfood.application;

import com.smartfood.domain.*;
import com.smartfood.notification.*;
import java.util.*;

/** Enforces legal order lifecycle transitions and notifies registered observers. */
public class OrderLifecycleService {
    private final List<OrderObserver> observers = new ArrayList<>();
    public OrderLifecycleService(NotificationService notifications) {
        addObserver(new NotificationOrderObserver(Objects.requireNonNull(notifications)));
    }
    public void addObserver(OrderObserver observer) { observers.add(Objects.requireNonNull(observer)); }
    public void removeObserver(OrderObserver observer) { observers.remove(observer); }
    public void changeStatus(Order order, OrderStatus next) {
        if(order==null||next==null) throw new IllegalArgumentException("Order and status are required");
        OrderStatus old=order.getStatus();
        if(!allowed(old,next)) throw new IllegalStateException("Invalid order status transition: "+old+" -> "+next);
        order.setStatus(next);
        for(OrderObserver observer:new ArrayList<>(observers)) observer.onStatusChanged(order,old,next);
    }
    private boolean allowed(OrderStatus old,OrderStatus next) {
        switch(old) {
            case PENDING: return next==OrderStatus.CONFIRMED||next==OrderStatus.CANCELLED;
            case CONFIRMED: return next==OrderStatus.PREPARING;
            case PREPARING: return next==OrderStatus.READY;
            case READY: return next==OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY: return next==OrderStatus.DELIVERED;
            default: return false;
        }
    }
}
