package com.example.checkout;

import com.example.checkout.notify.EmailConfirmation;
import com.example.checkout.notify.SmsConfirmation;
import com.example.checkout.notify.SmsNotifier;
import com.example.checkout.notify.SmtpEmailSender;
import com.example.checkout.payment.PaymentMethodFactory;
import com.example.checkout.payment.PaymentProcessor;
import com.example.checkout.persistence.MySqlOrderRepository;
import com.example.checkout.pricing.DiscountPolicies;
import com.example.checkout.pricing.PriceCalculator;
import com.example.checkout.shipping.ExpressShipping;
import com.example.checkout.shipping.InternationalSurcharge;
import com.example.checkout.shipping.StandardShipping;

import java.math.BigDecimal;
import java.util.List;

public class CheckoutApp {

    public static void main(String[] args) {
        OrderService service = createOrderService();

        for (Order order : sampleOrders()) {
            try {
                service.checkout(order);
            } catch (CheckoutException e) {
                System.out.println("Checkout failed for " + order.getId());
            }
            System.out.println();
        }

        service.cancel("ORD-1");
        service.cancel("ORD-3");
    }

    /** Composition root: the only place that knows the concrete classes. Spring/Guice/NestJS automate this. */
    public static OrderService createOrderService() {
        return new OrderService(
                new PriceCalculator(DiscountPolicies.standard()),
                new PaymentProcessor(PaymentMethodFactory.standard()),
                new MySqlOrderRepository(),
                List.of(
                        new EmailConfirmation(new SmtpEmailSender()),
                        new SmsConfirmation(new SmsNotifier()),
                        new ReceiptPrinter()));
    }

    private static List<Order> sampleOrders() {
        Order keyboardAndMice = order(new Order("ORD-1"), "ana@example.com", CustomerType.REGULAR, PaymentType.CREDIT_CARD);
        keyboardAndMice.addItem(new Item("Keyboard", new BigDecimal("49.99"), 1));
        keyboardAndMice.addItem(new Item("Mouse", new BigDecimal("19.99"), 2));

        Order monitor = order(new Order("ORD-2", new InternationalSurcharge(new ExpressShipping())), "bob@example.com", CustomerType.VIP, PaymentType.PAYPAL);
        monitor.setCustomerPhone("+34 600 000 000");
        monitor.addItem(new Item("Monitor", new BigDecimal("199.99"), 1));

        Order books = order(new Order("ORD-3", new InternationalSurcharge(new StandardShipping())), "carla@example.com", CustomerType.EMPLOYEE, PaymentType.GIFT_CARD);
        books.setGiftCardBalance(new BigDecimal("100.00"));
        books.addItem(new Item("Book", new BigDecimal("30.00"), 2));

        Order pens = order(new Order("ORD-4", new ExpressShipping()), "dan@example.com", CustomerType.REGULAR, PaymentType.GIFT_CARD);
        pens.setGiftCardBalance(new BigDecimal("10.00"));
        pens.addItem(new Item("Pen", new BigDecimal("2.50"), 10));

        Order empty = order(new Order("ORD-5"), "eve@example.com", CustomerType.REGULAR, PaymentType.CREDIT_CARD);

        return List.of(keyboardAndMice, monitor, books, pens, empty);
    }

    private static Order order(Order order, String email, CustomerType customerType, PaymentType paymentType) {
        order.setCustomerEmail(email);
        order.setCustomerType(customerType);
        order.setPaymentType(paymentType);
        return order;
    }
}
