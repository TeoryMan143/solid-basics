package com.example.checkout.payment;

import java.math.BigDecimal;

/**
 * Contract every implementation must honour (Liskov):
 * pay returns false when declined (never throws for a normal decline),
 * refund always gives the value back to the customer in some form.
 */
public interface PaymentMethod {

    /** @return true if the provider approved the charge */
    boolean pay(BigDecimal amount);

    /** Returns the amount to the customer. */
    void refund(BigDecimal amount);
}
