package com.example.checkout.shipping;

import java.math.BigDecimal;

public record StandardShipping() implements ShippingFee {
    private static final BigDecimal COST = new BigDecimal("5.99");

    @Override
    public BigDecimal cost() {
        return COST;
    }
}
