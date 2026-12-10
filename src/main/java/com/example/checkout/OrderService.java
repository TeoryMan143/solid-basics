package com.example.checkout;

import com.example.checkout.payment.PaymentProcessor;
import com.example.checkout.pricing.PriceBreakdown;
import com.example.checkout.pricing.PriceCalculator;

import java.util.List;

/** Only knows the order of the steps; each step is someone else's job (Facade). Creates nothing itself. */
public class OrderService {
    private final PriceCalculator priceCalculator;
    private final PaymentProcessor paymentProcessor;
    private final OrderRepository repository;
    private final List<OrderPlacedListener> listeners;

    public OrderService(PriceCalculator priceCalculator, PaymentProcessor paymentProcessor,
                        OrderRepository repository, List<OrderPlacedListener> listeners) {
        this.priceCalculator = priceCalculator;
        this.paymentProcessor = paymentProcessor;
        this.repository = repository;
        this.listeners = listeners;
    }

    public Order checkout(Order order) {
        validate(order);
        PriceBreakdown price = priceCalculator.calculate(order);
        paymentProcessor.charge(order, price.total());
        order.markPaid(price.subtotal(), price.discount(), price.shipping(), price.total());
        repository.save(order);
        listeners.forEach(listener -> listener.onOrderPlaced(order));
        return order;
    }

    public void cancel(String orderId) {
        Order order = repository.findById(orderId)
                .orElseThrow(() -> new CheckoutException("Order " + orderId + " not found"));
        paymentProcessor.refund(order);
        order.markCancelled();
        repository.save(order);
    }

    private static void validate(Order order) {
        if (order.getItems().isEmpty()) {
            throw new CheckoutException("Order " + order.getId() + " has no items");
        }
        if (order.getCustomerEmail() == null) {
            throw new CheckoutException("Order " + order.getId() + " has no customer email");
        }
    }
}
