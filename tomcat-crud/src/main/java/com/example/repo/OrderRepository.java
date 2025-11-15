package com.example.repo;

import com.example.model.Order;

import java.util.HashMap;
import java.util.Map;

public class OrderRepository {

    private final Map<Integer, Order> storage = new HashMap<>();

    public void save(Order order) {
        storage.put(order.getId(), order);
    }

    public Order find(int id) {
        return storage.get(id);
    }

    public boolean exists(int id) {
        return storage.containsKey(id);
    }

    public void delete(int id) {
        storage.remove(id);
    }
}
