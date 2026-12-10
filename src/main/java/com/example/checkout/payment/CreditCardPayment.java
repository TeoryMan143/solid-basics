package com.example.checkout.payment;

import java.math.BigDecimal;

public class CreditCardPayment extends PaymentMethod {
    @Override
    public boolean pay(BigDecimal amount) {
        System.out.println("[CreditCard] charged " + amount);
        return true;
    }

    @Override
    public void refund(BigDecimal amount) {
        System.out.println("[CreditCard] refunded " + amount);
    }
}
