package com.example.checkout;

import com.example.checkout.shipping.ExpressShipping;
import com.example.checkout.shipping.InternationalSurcharge;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Safety net for the refactoring. The golden-master test must stay green and unchanged at every step:
 * the program has to print exactly what it printed at step-0.
 * The smaller tests below pin the business rules; they change only when the public API changes.
 */
class CheckoutCharacterizationTest {

    @Test
    void mainOutputMatchesGoldenMaster() throws Exception {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        try {
            CheckoutApp.main(new String[0]);
        } finally {
            System.setOut(original);
        }

        assertEquals(readGoldenMaster(), captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n"));
    }

    @Test
    void vipGetsTenPercentOff() {
        Order order = order(new Order("T-1"), CustomerType.VIP, "100.00");

        Order paid = TestFixtures.orderService().checkout(order);

        assertEquals(new BigDecimal("10.00"), paid.getDiscount());
        assertEquals(new BigDecimal("95.99"), paid.getTotal());
    }

    @Test
    void employeeGetsTwentyPercentOff() {
        Order order = order(new Order("T-2"), CustomerType.EMPLOYEE, "100.00");

        Order paid = TestFixtures.orderService().checkout(order);

        assertEquals(new BigDecimal("20.00"), paid.getDiscount());
        assertEquals(new BigDecimal("85.99"), paid.getTotal());
    }

    @Test
    void internationalExpressChargesExpressPlusCustoms() {
        Order order = order(new Order("T-3", new InternationalSurcharge(new ExpressShipping())), CustomerType.REGULAR, "10.00");

        Order paid = TestFixtures.orderService().checkout(order);

        assertEquals(new BigDecimal("40.00"), paid.getShipping());
        assertEquals(new BigDecimal("50.00"), paid.getTotal());
    }

    @Test
    void orderWithoutItemsIsRejected() {
        Order order = new Order("T-4");
        order.setCustomerEmail("test@example.com");
        order.setCustomerType(CustomerType.REGULAR);
        order.setPaymentType(PaymentType.CREDIT_CARD);

        assertThrows(CheckoutException.class, () -> TestFixtures.orderService().checkout(order));
    }

    @Test
    void giftCardWithoutEnoughBalanceIsDeclined() {
        Order order = order(new Order("T-5"), CustomerType.REGULAR, "10.00");
        order.setPaymentType(PaymentType.GIFT_CARD);
        order.setGiftCardBalance(new BigDecimal("5.00"));

        assertThrows(CheckoutException.class, () -> TestFixtures.orderService().checkout(order));
    }

    private static Order order(Order order, CustomerType customerType, String price) {
        order.setCustomerEmail("test@example.com");
        order.setCustomerType(customerType);
        order.setPaymentType(PaymentType.CREDIT_CARD);
        order.addItem(new Item("Thing", new BigDecimal(price), 1));
        return order;
    }

    private String readGoldenMaster() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/golden-master.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        }
    }
}
