package com.example.checkout.persistence;

import com.example.checkout.Order;
import com.example.checkout.OrderRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Pretends to talk to MySQL: prints the SQL and keeps rows in memory. */
public class MySqlOrderRepository implements OrderRepository {
    private final Map<String, Order> table = new HashMap<>();

    @Override
    public void save(Order order) {
        if (table.containsKey(order.getId())) {
            System.out.println("[DB] UPDATE orders SET status = '" + order.getStatus()
                    + "' WHERE id = '" + order.getId() + "'");
        } else {
            System.out.println("[DB] INSERT INTO orders (id, status, total) VALUES ('"
                    + order.getId() + "', '" + order.getStatus() + "', " + order.getTotal() + ")");
        }
        table.put(order.getId(), order);
    }

    @Override
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(table.get(id));
    }
}
