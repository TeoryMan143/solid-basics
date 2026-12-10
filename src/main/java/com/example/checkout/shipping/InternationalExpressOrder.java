package com.example.checkout.shipping;

import java.math.BigDecimal;

// Can't extend both ExpressOrder and InternationalOrder, so the customs fee is copied here.
public class InternationalExpressOrder extends ExpressOrder {
    public InternationalExpressOrder(String id) {
        super(id);
    }

    @Override
    public BigDecimal getShippingCost() {
        return super.getShippingCost().add(new BigDecimal("25.00"));
    }
}
