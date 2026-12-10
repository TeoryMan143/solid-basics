package com.example.checkout;

/** The only place tests build an OrderService. When its constructor changes, change it here. */
final class TestFixtures {
    private TestFixtures() {}

    static OrderService orderService() {
        return CheckoutApp.createOrderService();
    }
}
