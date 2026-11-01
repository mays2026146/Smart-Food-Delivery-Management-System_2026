package com.smartfood.payment;
public class CashPaymentService implements PaymentService {
 public Payment processCash(int orderId,double amount){if(orderId<=0 || !Double.isFinite(amount) || amount<=0) throw new IllegalArgumentException("Invalid payment details"); Payment p=new Payment(orderId,amount,PaymentMethod.CASH);p.setStatus(PaymentStatus.PAID);return p;}
}
