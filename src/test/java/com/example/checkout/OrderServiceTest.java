package com.example.checkout;

import com.example.checkout.payment.PaymentMethod;
import com.example.checkout.payment.PaymentMethodFactory;
import com.example.checkout.payment.PaymentProcessor;
import com.example.checkout.pricing.PriceCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Possible only after step 6: no database, no providers, no console output. Just the workflow. */
class OrderServiceTest {
    private final InMemoryOrderRepository repository = new InMemoryOrderRepository();
    private final List<Order> announced = new ArrayList<>();
    private final FakePayment payment = new FakePayment();

    private final OrderService service = new OrderService(
            new PriceCalculator(Map.of()),
            new PaymentProcessor(new PaymentMethodFactory(Map.of(PaymentType.CREDIT_CARD, order -> payment))),
            repository,
            List.of(announced::add));

    @Test
    void paidOrderIsSavedAndAnnounced() {
        Order order = service.checkout(orderOf("10.00"));

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(order, repository.orders.get("T-1"));
        assertEquals(List.of(order), announced);
    }

    @Test
    void declinedOrderIsNeitherSavedNorAnnounced() {
        payment.approves = false;

        assertThrows(CheckoutException.class, () -> service.checkout(orderOf("10.00")));

        assertTrue(repository.orders.isEmpty());
        assertTrue(announced.isEmpty());
    }

    @Test
    void cancellingRefundsTheTotal() {
        service.checkout(orderOf("10.00"));

        service.cancel("T-1");

        assertEquals(List.of(new BigDecimal("15.99")), payment.refunds);
        assertEquals(OrderStatus.CANCELLED, repository.orders.get("T-1").getStatus());
    }

    private static Order orderOf(String price) {
        Order order = new Order("T-1");
        order.setCustomerEmail("test@example.com");
        order.setCustomerType(CustomerType.REGULAR);
        order.setPaymentType(PaymentType.CREDIT_CARD);
        order.addItem(new Item("Thing", new BigDecimal(price), 1));
        return order;
    }

    private static class FakePayment implements PaymentMethod {
        boolean approves = true;
        final List<BigDecimal> refunds = new ArrayList<>();

        @Override
        public boolean pay(BigDecimal amount) {
            return approves;
        }

        @Override
        public void refund(BigDecimal amount) {
            refunds.add(amount);
        }
    }
}
