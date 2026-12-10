package com.example.checkout.shipping;

import com.example.checkout.Order;

import java.math.BigDecimal;

public class InternationalOrder extends Order {
    public static final BigDecimal CUSTOMS_FEE = new BigDecimal("25.00");

    public InternationalOrder(String id) {
        super(id);
    }

    @Override
    public BigDecimal getShippingCost() {
        return super.getShippingCost().add(CUSTOMS_FEE);
    }
}
