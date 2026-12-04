package com.shop.oms.persistence;

import com.shop.oms.model.Order;

import java.util.List;

/**
 * defines how orders are loaded and saved, without saying where they are stored.
 * lets the service depend only on this interface, so tests can use an in-memory version.
 */
public interface OrderRepository {

    /** loads every saved order. */
    List<Order> loadAll() throws StorageException;

    /** saves the complete list of orders, replacing what was stored before. */
    void saveAll(List<Order> orders) throws StorageException;
}
