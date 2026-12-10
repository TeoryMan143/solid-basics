package com.example.checkout.payment;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Liskov as a test: one contract, run against every implementation. A new PaymentMethod goes in the list. */
class PaymentMethodContractTest {

    static Stream<PaymentMethod> allPaymentMethods() {
        return Stream.of(
                new CreditCardPayment(),
                new PayPalPayment(),
                new GiftCardPayment(new BigDecimal("100.00")));
    }

    @ParameterizedTest
    @MethodSource("allPaymentMethods")
    void canRefundWhatItCharged(PaymentMethod payment) {
        BigDecimal amount = new BigDecimal("10.00");

        assertTrue(payment.pay(amount));
        assertDoesNotThrow(() -> payment.refund(amount));
    }
}
