package com.example.checkout.pricing;

import com.example.checkout.CustomerType;
import com.example.checkout.Item;
import com.example.checkout.Order;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriceCalculatorTest {

    @Test
    void newDiscountRulePlugsInWithoutEditingTheCalculator() {
        DiscountPolicy flatOneEuroOff = subtotal -> BigDecimal.ONE;
        PriceCalculator calculator = new PriceCalculator(Map.of(CustomerType.REGULAR, flatOneEuroOff));

        PriceBreakdown price = calculator.calculate(regularOrderOf("10.00"));

        assertEquals(new BigDecimal("1.00"), price.discount());
    }

    @Test
    void customerTypeWithoutPolicyGetsNoDiscount() {
        PriceCalculator calculator = new PriceCalculator(Map.of());

        PriceBreakdown price = calculator.calculate(regularOrderOf("10.00"));

        assertEquals(new BigDecimal("0.00"), price.discount());
    }

    private static Order regularOrderOf(String price) {
        Order order = new Order("T-1");
        order.setCustomerType(CustomerType.REGULAR);
        order.addItem(new Item("Thing", new BigDecimal(price), 1));
        return order;
    }
}
