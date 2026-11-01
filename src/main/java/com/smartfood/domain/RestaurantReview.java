package com.smartfood.domain;

import java.time.LocalDateTime;

/** A customer's rating and written review for a restaurant after a delivered order. */
public final class RestaurantReview {
    private final int orderId;
    private final int restaurantId;
    private final String restaurantName;
    private final String customerUsername;
    private final int rating;
    private final String comment;
    private final LocalDateTime createdAt;
    public RestaurantReview(int orderId, int restaurantId, String restaurantName, String customerUsername, int rating, String comment, LocalDateTime createdAt) {
        if (orderId < 1 || restaurantId < 1) throw new IllegalArgumentException("رقم الطلب والمطعم غير صحيح");
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("التقييم يجب أن يكون من 1 إلى 5");
        if (customerUsername == null || customerUsername.isBlank()) throw new IllegalArgumentException("اسم العميل مطلوب");
        this.orderId=orderId; this.restaurantId=restaurantId; this.restaurantName=restaurantName == null ? "" : restaurantName;
        this.customerUsername=customerUsername; this.rating=rating; this.comment=comment == null ? "" : comment.trim();
        this.createdAt=createdAt == null ? LocalDateTime.now() : createdAt;
    }
    public int getOrderId(){return orderId;} public int getRestaurantId(){return restaurantId;} public String getRestaurantName(){return restaurantName;}
    public String getCustomerUsername(){return customerUsername;} public int getRating(){return rating;} public String getComment(){return comment;} public LocalDateTime getCreatedAt(){return createdAt;}
}
