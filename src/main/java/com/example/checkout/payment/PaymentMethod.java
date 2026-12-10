package com.example.checkout.payment;

import java.math.BigDecimal;

public abstract class PaymentMethod {

    // charges the amount, returns true if it worked
    public abstract boolean pay(BigDecimal amount);

    // gives the money back
    public abstract void refund(BigDecimal amount);
}
