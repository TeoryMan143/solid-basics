package com.example.checkout.pricing;

import com.example.checkout.CustomerType;

import java.math.BigDecimal;
import java.util.Map;

public final class DiscountPolicies {
    private DiscountPolicies() {}

    /** A new customer type is a new entry here, not an edit to PriceCalculator. */
    public static Map<CustomerType, DiscountPolicy> standard() {
        return Map.of(
                CustomerType.VIP, new PercentageDiscount(new BigDecimal("0.10")),
                CustomerType.EMPLOYEE, new PercentageDiscount(new BigDecimal("0.20")));
    }
}
