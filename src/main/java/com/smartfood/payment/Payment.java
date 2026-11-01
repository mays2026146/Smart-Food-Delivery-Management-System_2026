package com.smartfood.payment;
import java.io.Serializable; import java.time.LocalDateTime;
public class Payment implements Serializable {
 private final int orderId; private final double amount; private final PaymentMethod method; private PaymentStatus status; private final LocalDateTime createdAt;
 public Payment(int orderId,double amount,PaymentMethod method){if(amount<0)throw new IllegalArgumentException("Amount cannot be negative");this.orderId=orderId;this.amount=amount;this.method=method;this.status=PaymentStatus.PENDING;this.createdAt=LocalDateTime.now();}
 public int getOrderId(){return orderId;} public double getAmount(){return amount;} public PaymentMethod getMethod(){return method;} public PaymentStatus getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;} public void setStatus(PaymentStatus s){status=s;}
}
