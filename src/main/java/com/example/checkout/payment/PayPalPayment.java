package com.example.checkout.payment;

import java.math.BigDecimal;

public class PayPalPayment implements PaymentMethod {
    @Override
    public boolean pay(BigDecimal amount) {
        System.out.println("[PayPal] charged " + amount);
        return true;
    }

    @Override
    public void refund(BigDecimal amount) {
        System.out.println("[PayPal] refunded " + amount);
    }
}
