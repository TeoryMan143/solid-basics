package com.example.checkout.payment;

import java.math.BigDecimal;

public class GiftCardPayment implements PaymentMethod {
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
        balance = balance.add(amount);
        System.out.println("[GiftCard] refunded " + amount + " as store credit");
    }
}
