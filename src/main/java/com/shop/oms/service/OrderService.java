package com.shop.oms.service;

import com.shop.oms.model.Order;
import com.shop.oms.persistence.OrderRepository;
import com.shop.oms.persistence.StorageException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * applies the business rules of the shop: keeps the orders in memory, enforces unique order ids,
 * and saves the file after every create, edit and delete. contains no javafx code.
 */
public class OrderService {

    // keeps all orders in memory after they are loaded at start-up
    private final List<Order> orders = new ArrayList<>();
    // reads and writes the orders file through the repository interface
    private final OrderRepository repository;
    // checks the order data before anything is saved
    private final OrderValidator validator;

    /** creates the service with the repository and validator it should use. */
    public OrderService(OrderRepository repository, OrderValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    /** replaces the in-memory list with the orders stored in the file. */
    public void loadOrders() throws StorageException {
        orders.clear();
        orders.addAll(repository.loadAll());
    }

    /** returns a read-only list of all orders, so other classes can't change it directly. */
    public List<Order> getAllOrders() {
        return Collections.unmodifiableList(orders);
    }

    /** searches for the order with the given id and returns an empty Optional if there is none (fr4). */
    public Optional<Order> searchOrder(String id) {
        int index = indexOf(id);
        return index < 0 ? Optional.empty() : Optional.of(orders.get(index));
    }

    /** validates a new order, checks that its id is not used yet, adds it and saves the file (fr1, fr2, fr8). */
    public void createOrder(Order order) throws ValidationException, StorageException {
        validator.validateOrder(order);
        normalise(order);
        // rejects an id that already belongs to another order
        if (existsById(order.getOrderId())) {
            throw new ValidationException("An order with ID \"" + order.getOrderId() + "\" already exists.");
        }
        orders.add(order);
        try {
            repository.saveAll(orders);
        } catch (StorageException e) {
            // removes the order again so memory and file stay the same
            orders.remove(order);
            throw e;
        }
    }

    /** validates an edited order and replaces the saved order that has the same id (fr5, fr8). */
    public void updateOrder(Order order) throws ValidationException, StorageException {
        validator.validateOrder(order);
        normalise(order);
        int index = indexOf(order.getOrderId());
        if (index < 0) {
            throw new ValidationException("Order \"" + order.getOrderId() + "\" was not found.");
        }
        Order previous = orders.set(index, order);
        try {
            repository.saveAll(orders);
        } catch (StorageException e) {
            // puts the previous version back if the file could not be saved
            orders.set(index, previous);
            throw e;
        }
    }

    /** deletes the order with the given id and returns false if it did not exist (fr6, fr8); the gui asks for confirmation first. */
    public boolean deleteOrder(String id) throws StorageException {
        int index = indexOf(id);
        if (index < 0) {
            return false;
        }
        Order removed = orders.remove(index);
        try {
            repository.saveAll(orders);
        } catch (StorageException e) {
            // restores the order at its old position if the file could not be saved
            orders.add(index, removed);
            throw e;
        }
        return true;
    }

    /** checks whether an order with this id already exists. */
    private boolean existsById(String id) {
        return indexOf(id) >= 0;
    }

    /** finds the position of the order with this id, ignoring spaces around it, or returns -1. */
    private int indexOf(String id) {
        if (id == null || id.trim().isEmpty()) {
            return -1;
        }
        String wanted = id.trim();
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getOrderId().trim().equals(wanted)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * removes the spaces around the order id and customer name before the order is stored,
     * so " 1001 " and "1001" are treated as the same order (improvement made after testing).
     */
    private static void normalise(Order order) {
        order.setOrderId(order.getOrderId().trim());
        order.setCustomerName(order.getCustomerName().trim());
    }
}
