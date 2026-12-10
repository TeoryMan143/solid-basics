package com.example.checkout.persistence;

import com.example.checkout.Order;

import java.util.HashMap;
import java.util.Map;

// Pretends to talk to MySQL: prints the SQL and keeps rows in memory.
public class MySqlOrderRepository {
    private final Map<String, Order> table = new HashMap<>();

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

    // returns null if not found
    public Order find(String id) {
        return table.get(id);
    }
}
