package com.shop.oms.service;

import com.shop.oms.model.Order;
import com.shop.oms.model.OrderLine;

import java.math.BigDecimal;

/**
 * checks the input rules of nfr3: no empty required fields, no negative prices,
 * whole-number quantities of 1 or more, and at least one product per order.
 * converts the text typed in the form into numbers, so the gui never parses anything itself.
 */
public class OrderValidator {

    /** checks the three product fields typed in the form and returns a valid OrderLine. */
    public OrderLine parseLine(String name, String price, String qty) throws ValidationException {
        // rejects an empty product name
        if (isBlank(name)) {
            throw new ValidationException("Please enter the product name.");
        }
        BigDecimal unitPrice = parsePrice(price);
        int quantity = parseQuantity(qty);
        // removes extra spaces around the name before creating the line
        return new OrderLine(name.trim(), unitPrice, quantity);
    }

    /** checks a whole order before it is saved and throws a ValidationException at the first problem. */
    public void validateOrder(Order order) throws ValidationException {
        if (order == null) {
            throw new ValidationException("There is no order to save.");
        }
        if (isBlank(order.getOrderId())) {
            throw new ValidationException("Please enter the order ID.");
        }
        if (isBlank(order.getCustomerName())) {
            throw new ValidationException("Please enter the customer name.");
        }
        // requires at least one product (fr2)
        if (order.getLines().isEmpty()) {
            throw new ValidationException("An order needs at least one product.");
        }
        // checks every line again, because quantities can change while editing
        for (OrderLine line : order.getLines()) {
            if (isBlank(line.getProductName())) {
                throw new ValidationException("Every product needs a name.");
            }
            if (line.getUnitPrice() == null || line.getUnitPrice().signum() < 0) {
                throw new ValidationException("The price of \"" + line.getProductName() + "\" cannot be negative.");
            }
            if (line.getQuantity() < 1) {
                throw new ValidationException("The quantity of \"" + line.getProductName() + "\" must be at least 1.");
            }
        }
    }

    /** converts the price text into a BigDecimal and rejects empty, non-numeric or negative prices. */
    private BigDecimal parsePrice(String text) throws ValidationException {
        if (isBlank(text)) {
            throw new ValidationException("Please enter the unit price.");
        }
        BigDecimal price;
        try {
            // accepts both 19.99 and 19,99, since the decimal comma is common in europe
            price = new BigDecimal(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException("The price must be a number, for example 19.99.");
        }
        if (price.signum() < 0) {
            throw new ValidationException("The price cannot be negative.");
        }
        return price;
    }

    /** converts the quantity text into an int and rejects empty, decimal, non-numeric or values below 1. */
    private int parseQuantity(String text) throws ValidationException {
        if (isBlank(text)) {
            throw new ValidationException("Please enter the quantity.");
        }
        int quantity;
        try {
            // rejects decimals such as 2.5, because parseInt only accepts whole numbers
            quantity = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("The quantity must be a whole number, for example 2.");
        }
        if (quantity < 1) {
            throw new ValidationException("The quantity must be at least 1.");
        }
        return quantity;
    }

    /** checks whether a text is null, empty or only spaces. */
    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
