package com.example.checkout;

import com.example.checkout.shipping.ExpressOrder;
import com.example.checkout.shipping.InternationalExpressOrder;
import com.example.checkout.shipping.InternationalOrder;

import java.math.BigDecimal;
import java.util.List;

public class CheckoutApp {

    public static void main(String[] args) {
        OrderService service = new OrderService();

        Order o1 = new Order("ORD-1");
        o1.setCustomerEmail("ana@example.com");
        o1.setCustomerType("REGULAR");
        o1.setPaymentType("CREDIT_CARD");
        o1.getItems().add(new Item("Keyboard", new BigDecimal("49.99"), 1));
        o1.getItems().add(new Item("Mouse", new BigDecimal("19.99"), 2));

        Order o2 = new InternationalExpressOrder("ORD-2");
        o2.setCustomerEmail("bob@example.com");
        o2.setCustomerPhone("+34 600 000 000");
        o2.setCustomerType("VIP");
        o2.setPaymentType("PAYPAL");
        o2.getItems().add(new Item("Monitor", new BigDecimal("199.99"), 1));

        Order o3 = new InternationalOrder("ORD-3");
        o3.setCustomerEmail("carla@example.com");
        o3.setCustomerType("EMPLOYEE");
        o3.setPaymentType("GIFT_CARD");
        o3.setGiftCardBalance(new BigDecimal("100.00"));
        o3.getItems().add(new Item("Book", new BigDecimal("30.00"), 2));

        Order o4 = new ExpressOrder("ORD-4");
        o4.setCustomerEmail("dan@example.com");
        o4.setCustomerType("REGULAR");
        o4.setPaymentType("GIFT_CARD");
        o4.setGiftCardBalance(new BigDecimal("10.00"));
        o4.getItems().add(new Item("Pen", new BigDecimal("2.50"), 10));

        Order o5 = new Order("ORD-5");
        o5.setCustomerEmail("eve@example.com");
        o5.setCustomerType("REGULAR");
        o5.setPaymentType("CREDIT_CARD");

        for (Order o : List.of(o1, o2, o3, o4, o5)) {
            Order result = service.proc(o);
            if (result == null) {
                System.out.println("Checkout failed for " + o.getId());
            }
            System.out.println();
        }

        service.cancel("ORD-1");
        service.cancel("ORD-3");
    }
}
