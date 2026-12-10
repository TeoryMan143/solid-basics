package com.example.checkout.payment;

import java.math.BigDecimal;

public abstract class PaymentMethod {

    /** @return true if the provider approved the charge */
    public abstract boolean pay(BigDecimal amount);

    /** Returns the amount to the customer. */
    public abstract void refund(BigDecimal amount);
}
