package com.example.checkout.shipping;

import java.math.BigDecimal;

/** Decorator: adds customs to ANY shipping fee, so no International* subclass per shipping speed. */
public record InternationalSurcharge(ShippingFee base) implements ShippingFee {
    private static final BigDecimal CUSTOMS_FEE = new BigDecimal("25.00");

    @Override
    public BigDecimal cost() {
        return base.cost().add(CUSTOMS_FEE);
    }
}
