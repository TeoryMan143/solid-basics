package com.example.checkout.shipping;

import com.example.checkout.Order;

import java.math.BigDecimal;

public class InternationalOrder extends Order {
    public InternationalOrder(String id) {
        super(id);
    }

    @Override
    public BigDecimal getShippingCost() {
        // standard + customs fee
        return super.getShippingCost().add(new BigDecimal("25.00"));
    }
}
