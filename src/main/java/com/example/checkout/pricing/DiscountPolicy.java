package com.example.checkout.pricing;

import java.math.BigDecimal;

/** Strategy: one implementation per way of discounting. */
@FunctionalInterface
public interface DiscountPolicy {
    DiscountPolicy NONE = subtotal -> BigDecimal.ZERO;

    BigDecimal discountFor(BigDecimal subtotal);
}
