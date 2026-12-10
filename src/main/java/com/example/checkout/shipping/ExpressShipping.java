package com.example.checkout.shipping;

import java.math.BigDecimal;

public record ExpressShipping() implements ShippingFee {
    private static final BigDecimal COST = new BigDecimal("15.00");

    @Override
    public BigDecimal cost() {
        return COST;
    }
}
