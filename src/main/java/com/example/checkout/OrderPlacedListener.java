package com.example.checkout;

/** Observer: anything that must react to a paid order. OrderService doesn't know who is listening. */
@FunctionalInterface
public interface OrderPlacedListener {
    void onOrderPlaced(Order order);
}
