package com.smartfood.application;

import com.smartfood.domain.*;
import com.smartfood.exception.OrderValidationException;
import com.smartfood.persistence.OrderRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Handles food-order creation, validation and cancellation. */
public class OrderService {
    private final OrderRepository orderRepository;
    public OrderService(OrderRepository orderRepository) { this.orderRepository = orderRepository; }
    public Order placeOrder(User customer, Restaurant restaurant, Map<MenuItem,Integer> requestedItems, DeliveryAddress address) throws OrderValidationException {
        return placeOrder(customer, restaurant, requestedItems, address, OrderType.STANDARD, null, 0.0, 5.0);
    }
    public Order placeOrder(User customer, Restaurant restaurant, Map<MenuItem,Integer> requestedItems, DeliveryAddress address,
                            OrderType orderType, LocalDateTime scheduledTime, double deliveryFee) throws OrderValidationException {
        return placeOrder(customer, restaurant, requestedItems, address, orderType, scheduledTime, deliveryFee, 5.0);
    }
    public Order placeOrder(User customer, Restaurant restaurant, Map<MenuItem,Integer> requestedItems, DeliveryAddress address,
                            OrderType orderType, LocalDateTime scheduledTime, double deliveryFee, double deliveryDistanceKm) throws OrderValidationException {
        validateCustomer(customer); validateRestaurant(restaurant); validateAddress(restaurant,address); validateItems(restaurant,requestedItems);
        try { OrderTypeRules.validate(orderType, scheduledTime); }
        catch (IllegalArgumentException ex) { throw new OrderValidationException(ex.getMessage()); }
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<MenuItem,Integer> entry : requestedItems.entrySet()) orderItems.add(new OrderItem(entry.getKey(),entry.getValue()));
        Order order = new Order(orderRepository.nextId(),customer,restaurant,orderItems,address,orderType,scheduledTime,deliveryFee,deliveryDistanceKm);
        if(order.getTotal()<restaurant.getMinimumOrderValue()) throw new OrderValidationException("Order is below the minimum order value of "+restaurant.getMinimumOrderValue()+" ILS.");
        return orderRepository.save(order);
    }
    public void cancelOrder(int orderId) throws OrderValidationException {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new OrderValidationException("Order not found: "+orderId));
        if(order.getStatus()!=OrderStatus.PENDING)throw new OrderValidationException("Only pending orders can be cancelled.");
        order.cancel(); orderRepository.save(order);
    }
    public Order findOrder(int orderId) throws OrderValidationException {return orderRepository.findById(orderId).orElseThrow(()->new OrderValidationException("Order not found: "+orderId));}
    private void validateCustomer(User c)throws OrderValidationException{if(c==null)throw new OrderValidationException("Customer is required.");}
    private void validateRestaurant(Restaurant r)throws OrderValidationException{if(r==null)throw new OrderValidationException("Restaurant is required.");if(!r.isOpen())throw new OrderValidationException("Restaurant is closed.");}
    private void validateAddress(Restaurant r,DeliveryAddress a)throws OrderValidationException{if(a==null||!a.isValid())throw new OrderValidationException("Invalid delivery address.");if(!r.serves(a))throw new OrderValidationException("Restaurant is outside the delivery zone.");}
    private void validateItems(Restaurant r,Map<MenuItem,Integer> items)throws OrderValidationException{
        if(items==null||items.isEmpty())throw new OrderValidationException("Order cannot be empty.");
        for(Map.Entry<MenuItem,Integer> e:items.entrySet()){MenuItem item=e.getKey();Integer q=e.getValue();if(item==null||!r.getMenuItems().contains(item))throw new OrderValidationException("Menu item does not belong to the selected restaurant.");if(!item.isAvailable())throw new OrderValidationException("Unavailable menu items cannot be ordered.");if(q==null||q<=0)throw new OrderValidationException("Quantity must be greater than zero.");}
    }
}
