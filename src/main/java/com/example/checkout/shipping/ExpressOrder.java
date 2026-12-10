package com.example.checkout.shipping;

import com.example.checkout.Order;

import java.math.BigDecimal;

public class ExpressOrder extends Order {
    public ExpressOrder(String id) {
        super(id);
    }

    @Override
    public BigDecimal getShippingCost() {
        return new BigDecimal("15.00");
    }
}
