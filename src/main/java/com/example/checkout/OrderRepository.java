package com.example.checkout;

import java.util.Optional;

/** Owned by the high-level code (it lives next to OrderService), implemented by the low-level details. */
public interface OrderRepository {
    void save(Order order);

    Optional<Order> findById(String id);
}
