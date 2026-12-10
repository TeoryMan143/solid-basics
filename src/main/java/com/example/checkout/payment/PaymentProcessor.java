package com.example.checkout.payment;

import com.example.checkout.CheckoutException;
import com.example.checkout.Order;

import java.math.BigDecimal;

/** Reason to change: payment providers (finance). */
public class PaymentProcessor {

    public void charge(Order order, BigDecimal amount) {
        boolean approved = createPaymentMethod(order).pay(amount);
        if (!approved) {
            throw new CheckoutException("Payment declined for order " + order.getId());
        }
    }

    public void refund(Order order) {
        PaymentMethod payment = createPaymentMethod(order);
        // Still an LSP smell: GiftCardPayment.refund throws, so we have to special-case it (fixed in step 4).
        if (payment instanceof GiftCardPayment) {
            System.out.println("[GiftCard] refunded " + order.getTotal() + " as store credit");
        } else {
            payment.refund(order.getTotal());
        }
    }

    private static PaymentMethod createPaymentMethod(Order order) {
        return switch (order.getPaymentType()) {
            case CREDIT_CARD -> new CreditCardPayment();
            case PAYPAL -> new PayPalPayment();
            case GIFT_CARD -> new GiftCardPayment(order.getGiftCardBalance());
        };
    }
}
