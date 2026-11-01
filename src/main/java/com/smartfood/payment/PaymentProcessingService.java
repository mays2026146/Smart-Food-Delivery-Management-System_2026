
package com.smartfood.payment;

import java.util.Objects;

/**
 * Handles payment processing through an injectable PaymentService.
 */
public class PaymentProcessingService {

    private final PaymentService paymentService;

    public PaymentProcessingService(PaymentService paymentService) {
        this.paymentService = Objects.requireNonNull(paymentService);
    }

    /**
     * Processes a cash payment for an order.
     *
     * @param orderId the order identifier
     * @param amount the payment amount
     * @return the processed payment
     */
    public Payment processCash(int orderId, double amount) {

        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        return paymentService.processCash(orderId, amount);
    }
}
