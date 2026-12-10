package com.example.checkout.pricing;

import java.math.BigDecimal;

public record PercentageDiscount(BigDecimal rate) implements DiscountPolicy {
    @Override
    public BigDecimal discountFor(BigDecimal subtotal) {
        return subtotal.multiply(rate);
    }
}
