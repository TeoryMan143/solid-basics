package com.example.checkout.shipping;

import java.math.BigDecimal;

public class InternationalExpressOrder extends ExpressOrder {
    public InternationalExpressOrder(String id) {
        super(id);
    }

    @Override
    public BigDecimal getShippingCost() {
        return super.getShippingCost().add(InternationalOrder.CUSTOMS_FEE);
    }
}
