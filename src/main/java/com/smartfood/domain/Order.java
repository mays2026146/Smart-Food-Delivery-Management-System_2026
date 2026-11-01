package com.smartfood.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Represents a food delivery order, including the customer-selected delivery type. */
public class Order implements Serializable {
    private static final long serialVersionUID = -2947497910228615623L;
    private final int id;
    private final User customer;
    private final Restaurant restaurant;
    private final List<OrderItem> items;
    private final DeliveryAddress deliveryAddress;
    private final double total;
    private OrderStatus status;
    private OrderType orderType;
    private LocalDateTime scheduledTime;
    private double deliveryFee;
    private double deliveryDistanceKm;
    /** May be null when loading orders saved by earlier versions. */
    private List<OrderStatusEvent> statusHistory = new ArrayList<>();

    public Order(int id, User customer, Restaurant restaurant, List<OrderItem> items, DeliveryAddress deliveryAddress) {
        this(id, customer, restaurant, items, deliveryAddress, OrderType.STANDARD, null, 0.0, 5.0);
    }
    public Order(int id, User customer, Restaurant restaurant, List<OrderItem> items, DeliveryAddress deliveryAddress,
                 OrderType orderType, LocalDateTime scheduledTime, double deliveryFee) {
        this(id, customer, restaurant, items, deliveryAddress, orderType, scheduledTime, deliveryFee, 5.0);
    }
    public Order(int id, User customer, Restaurant restaurant, List<OrderItem> items, DeliveryAddress deliveryAddress,
                 OrderType orderType, LocalDateTime scheduledTime, double deliveryFee, double deliveryDistanceKm) {
        if (deliveryFee < 0 || !Double.isFinite(deliveryFee)) throw new IllegalArgumentException("Delivery fee must be non-negative");
        if (!Double.isFinite(deliveryDistanceKm) || deliveryDistanceKm < 0) throw new IllegalArgumentException("Delivery distance must be non-negative");
        OrderTypeRules.validate(orderType, scheduledTime);
        this.id=id; this.customer=customer; this.restaurant=restaurant; this.items=new ArrayList<>(items);
        this.deliveryAddress=deliveryAddress; this.total=calculateTotal(); this.status=OrderStatus.PENDING;
        this.orderType=orderType; this.scheduledTime=scheduledTime; this.deliveryFee=deliveryFee; this.deliveryDistanceKm=deliveryDistanceKm;
        this.statusHistory.add(new OrderStatusEvent(OrderStatus.PENDING, LocalDateTime.now(), "تم إنشاء الطلب"));
    }
    private double calculateTotal(){return items.stream().mapToDouble(OrderItem::getSubtotal).sum();}
    public int getId(){return id;} public User getCustomer(){return customer;} public Restaurant getRestaurant(){return restaurant;}
    public List<OrderItem> getItems(){return Collections.unmodifiableList(items);} public DeliveryAddress getDeliveryAddress(){return deliveryAddress;}
    public double getTotal(){return total;} public int getTotalItemCount(){return items.stream().mapToInt(OrderItem::getQuantity).sum();} public double getGrandTotal(){return total + getDeliveryFee();} public OrderStatus getStatus(){return status;}
    public OrderType getOrderType(){return orderType == null ? OrderType.STANDARD : orderType;}
    public LocalDateTime getScheduledTime(){return scheduledTime;} public double getDeliveryFee(){return deliveryFee;}
    public double getDeliveryDistanceKm(){return deliveryDistanceKm > 0 ? deliveryDistanceKm : 5.0;}
    public void setDeliveryFee(double value){if(!Double.isFinite(value)||value<0)throw new IllegalArgumentException("Delivery fee must be non-negative");deliveryFee=Math.round(value*100.0)/100.0;}
    public synchronized List<OrderStatusEvent> getStatusHistory() {
        if (statusHistory == null || statusHistory.isEmpty()) {
            List<OrderStatusEvent> legacy = new ArrayList<>();
            legacy.add(new OrderStatusEvent(status == null ? OrderStatus.PENDING : status, LocalDateTime.now(), "الحالة الحالية من طلب محفوظ سابقاً"));
            return Collections.unmodifiableList(legacy);
        }
        return Collections.unmodifiableList(new ArrayList<>(statusHistory));
    }
    public synchronized void cancel(){if(status!=OrderStatus.PENDING)throw new IllegalStateException("Only pending orders can be cancelled.");setStatus(OrderStatus.CANCELLED);}
    public synchronized void setStatus(OrderStatus status){
        if(status==null)throw new IllegalArgumentException("Status is required");
        if(this.status == status) return;
        OrderStatus previous = this.status;
        if(statusHistory==null) statusHistory=new ArrayList<>();
        if(statusHistory.isEmpty() && previous != null) statusHistory.add(new OrderStatusEvent(previous, LocalDateTime.now(), "الحالة السابقة للطلب"));
        this.status=status;
        statusHistory.add(new OrderStatusEvent(status, LocalDateTime.now(), "تم تحديث حالة الطلب إلى " + status));
    }
    @Override public String toString(){return "Order #"+id+" - "+getOrderType()+" - "+status+" - "+String.format("%.2f",getGrandTotal())+" ILS";}
}
