package com.smartfood.payment;
/** Payment processing boundary, deliberately mockable in unit tests. */
public interface PaymentService { Payment processCash(int orderId, double amount); }
