package com.example.checkout.pricing;

import com.example.checkout.CustomerType;
import com.example.checkout.Item;
import com.example.checkout.Order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/** Reason to change: how a price is put together. Which discounts exist is no longer its business. */
public class PriceCalculator {
    private final Map<CustomerType, DiscountPolicy> discountPolicies;

    public PriceCalculator(Map<CustomerType, DiscountPolicy> discountPolicies) {
        this.discountPolicies = discountPolicies;
    }

    public PriceBreakdown calculate(Order order) {
        BigDecimal subtotal = order.getItems().stream()
                .map(Item::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = discountPolicies.getOrDefault(order.getCustomerType(), DiscountPolicy.NONE)
                .discountFor(subtotal)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = order.getShippingCost();
        return new PriceBreakdown(subtotal, discount, shipping, subtotal.subtract(discount).add(shipping));
    }
}
