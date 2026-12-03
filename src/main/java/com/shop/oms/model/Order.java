package com.shop.oms.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * represents a customer order: a unique order id, the customer name and its order lines.
 * calculates the order total from the lines (fr7).
 */
public class Order {

    // stores the unique id chosen by the employee (fr1)
    private String orderId;
    // stores the name of the customer who placed the order
    private String customerName;
    // keeps the products of the order; an order owns its lines (composition)
    private List<OrderLine> lines = new ArrayList<>();

    /** creates an empty draft order, used by the "new order" form. */
    public Order() {
    }

    /** creates an order with the given id and customer name and no products yet. */
    public Order(String orderId, String customerName) {
        this.orderId = orderId;
        this.customerName = customerName;
    }

    /** returns the order id. */
    public String getOrderId() {
        return orderId;
    }

    /** sets the order id; only called while creating an order, since the edit form keeps the id read-only. */
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    /** returns the customer name. */
    public String getCustomerName() {
        return customerName;
    }

    /** changes the customer name. */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /** adds a product line to the order (fr2). */
    public void addLine(OrderLine line) {
        ensureLines();
        lines.add(line);
    }

    /** removes a product line from the order. */
    public void removeLine(OrderLine line) {
        ensureLines();
        lines.remove(line);
    }

    /** returns a read-only view of the lines, so they can only change through addLine and removeLine. */
    public List<OrderLine> getLines() {
        ensureLines();
        return Collections.unmodifiableList(lines);
    }

    /** calculates the order total as the sum of all line subtotals (fr7). */
    public BigDecimal getTotal() {
        // starts from 0.00 so an order without lines still shows two decimals
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (OrderLine line : getLines()) {
            total = total.add(line.getSubtotal());
        }
        return total;
    }

    /** creates a deep copy, so an order can be edited without changing the saved one until "save". */
    public Order copy() {
        Order copy = new Order(orderId, customerName);
        // copies every line too, otherwise both orders would share the same line objects
        for (OrderLine line : getLines()) {
            copy.addLine(line.copy());
        }
        return copy;
    }

    /** recreates the list when a json file without a "lines" entry left it null. */
    private void ensureLines() {
        if (lines == null) {
            lines = new ArrayList<>();
        }
    }
}