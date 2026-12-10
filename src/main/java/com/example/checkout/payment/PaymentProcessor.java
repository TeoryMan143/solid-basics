package com.example.checkout.payment;

import com.example.checkout.CheckoutException;
import com.example.checkout.Order;

import java.math.BigDecimal;

/** Reason to change: the charge/refund workflow. Which providers exist is the factory's business. */
public class PaymentProcessor {
    private final PaymentMethodFactory paymentMethods;

    public PaymentProcessor(PaymentMethodFactory paymentMethods) {
        this.paymentMethods = paymentMethods;
    }

    public void charge(Order order, BigDecimal amount) {
        boolean approved = paymentMethods.create(order).pay(amount);
        if (!approved) {
            throw new CheckoutException("Payment declined for order " + order.getId());
        }
    }

    public void refund(Order order) {
        paymentMethods.create(order).refund(order.getTotal());
    }
}
