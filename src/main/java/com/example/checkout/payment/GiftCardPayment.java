package com.example.checkout.payment;

import java.math.BigDecimal;

public class GiftCardPayment extends PaymentMethod {
    private BigDecimal balance;

    public GiftCardPayment(BigDecimal balance) {
        this.balance = balance;
    }

    @Override
    public boolean pay(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            System.out.println("[GiftCard] declined: balance " + balance + " < " + amount);
            return false;
        }
        balance = balance.subtract(amount);
        System.out.println("[GiftCard] charged " + amount);
        return true;
    }

    @Override
    public void refund(BigDecimal amount) {
        throw new UnsupportedOperationException("Gift cards cannot be refunded");
    }
}
