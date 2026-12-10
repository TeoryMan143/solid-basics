package com.example.checkout.payment;

import com.example.checkout.CheckoutException;
import com.example.checkout.Order;
import com.example.checkout.PaymentType;

import java.util.Map;
import java.util.function.Function;

/** Factory: knows how to build the right PaymentMethod for an order. New provider = new entry. */
public class PaymentMethodFactory {
    private final Map<PaymentType, Function<Order, PaymentMethod>> creators;

    public PaymentMethodFactory(Map<PaymentType, Function<Order, PaymentMethod>> creators) {
        this.creators = creators;
    }

    public static PaymentMethodFactory standard() {
        return new PaymentMethodFactory(Map.of(
                PaymentType.CREDIT_CARD, order -> new CreditCardPayment(),
                PaymentType.PAYPAL, order -> new PayPalPayment(),
                PaymentType.GIFT_CARD, order -> new GiftCardPayment(order.getGiftCardBalance())));
    }

    public PaymentMethod create(Order order) {
        Function<Order, PaymentMethod> creator = creators.get(order.getPaymentType());
        if (creator == null) {
            throw new CheckoutException("Unsupported payment type " + order.getPaymentType());
        }
        return creator.apply(order);
    }
}
