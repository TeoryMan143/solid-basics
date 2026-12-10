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
        PaymentMethod payment = paymentMethods.create(order);
        // Still an LSP smell: GiftCardPayment.refund throws, so we have to special-case it (fixed in step 4).
        if (payment instanceof GiftCardPayment) {
            System.out.println("[GiftCard] refunded " + order.getTotal() + " as store credit");
        } else {
            payment.refund(order.getTotal());
        }
    }
}
