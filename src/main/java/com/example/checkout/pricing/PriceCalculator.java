package com.example.checkout.pricing;

import com.example.checkout.CustomerType;
import com.example.checkout.Item;
import com.example.checkout.Order;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Reason to change: pricing rules (marketing). */
public class PriceCalculator {
    private static final BigDecimal VIP_DISCOUNT_RATE = new BigDecimal("0.10");
    private static final BigDecimal EMPLOYEE_DISCOUNT_RATE = new BigDecimal("0.20");

    public PriceBreakdown calculate(Order order) {
        BigDecimal subtotal = order.getItems().stream()
                .map(Item::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = discountFor(order.getCustomerType(), subtotal);
        BigDecimal shipping = order.getShippingCost();
        return new PriceBreakdown(subtotal, discount, shipping, subtotal.subtract(discount).add(shipping));
    }

    private static BigDecimal discountFor(CustomerType customerType, BigDecimal subtotal) {
        BigDecimal rate = switch (customerType) {
            case REGULAR -> BigDecimal.ZERO;
            case VIP -> VIP_DISCOUNT_RATE;
            case EMPLOYEE -> EMPLOYEE_DISCOUNT_RATE;
        };
        return subtotal.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
