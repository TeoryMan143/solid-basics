package com.example.checkout.shipping;

import com.example.checkout.Order;

import java.math.BigDecimal;

public class ExpressOrder extends Order {
    public static final BigDecimal EXPRESS_SHIPPING = new BigDecimal("15.00");

    public ExpressOrder(String id) {
        super(id);
    }

    @Override
    public BigDecimal getShippingCost() {
        return EXPRESS_SHIPPING;
    }
}
