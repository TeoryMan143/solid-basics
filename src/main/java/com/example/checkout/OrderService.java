package com.example.checkout;

import com.example.checkout.notify.EmailConfirmation;
import com.example.checkout.notify.SmsConfirmation;
import com.example.checkout.notify.SmsNotifier;
import com.example.checkout.notify.SmtpEmailSender;
import com.example.checkout.payment.PaymentMethodFactory;
import com.example.checkout.payment.PaymentProcessor;
import com.example.checkout.persistence.MySqlOrderRepository;
import com.example.checkout.pricing.DiscountPolicies;
import com.example.checkout.pricing.PriceBreakdown;
import com.example.checkout.pricing.PriceCalculator;

import java.util.List;

/** Only knows the order of the steps; each step is someone else's job (Facade). */
public class OrderService {
    private final PriceCalculator priceCalculator = new PriceCalculator(DiscountPolicies.standard());
    private final PaymentProcessor paymentProcessor = new PaymentProcessor(PaymentMethodFactory.standard());
    private final MySqlOrderRepository repository = new MySqlOrderRepository();
    private final List<OrderPlacedListener> listeners = List.of(
            new EmailConfirmation(new SmtpEmailSender()),
            new SmsConfirmation(new SmsNotifier()),
            new ReceiptPrinter());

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
