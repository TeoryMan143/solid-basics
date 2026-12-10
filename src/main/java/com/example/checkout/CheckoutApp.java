package com.example.checkout;

import com.example.checkout.shipping.ExpressOrder;
import com.example.checkout.shipping.InternationalExpressOrder;
import com.example.checkout.shipping.InternationalOrder;

import java.math.BigDecimal;
import java.util.List;

public class CheckoutApp {

    public static void main(String[] args) {
        OrderService service = new OrderService();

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

    private static List<Order> sampleOrders() {
        Order keyboardAndMice = order(new Order("ORD-1"), "ana@example.com", CustomerType.REGULAR, PaymentType.CREDIT_CARD);
        keyboardAndMice.addItem(new Item("Keyboard", new BigDecimal("49.99"), 1));
        keyboardAndMice.addItem(new Item("Mouse", new BigDecimal("19.99"), 2));

        Order monitor = order(new InternationalExpressOrder("ORD-2"), "bob@example.com", CustomerType.VIP, PaymentType.PAYPAL);
        monitor.setCustomerPhone("+34 600 000 000");
        monitor.addItem(new Item("Monitor", new BigDecimal("199.99"), 1));

        Order books = order(new InternationalOrder("ORD-3"), "carla@example.com", CustomerType.EMPLOYEE, PaymentType.GIFT_CARD);
        books.setGiftCardBalance(new BigDecimal("100.00"));
        books.addItem(new Item("Book", new BigDecimal("30.00"), 2));

        Order pens = order(new ExpressOrder("ORD-4"), "dan@example.com", CustomerType.REGULAR, PaymentType.GIFT_CARD);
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
