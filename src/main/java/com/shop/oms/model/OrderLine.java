package com.shop.oms.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * represents one product inside an order: its name, unit price (in euros) and quantity.
 * calculates the subtotal on demand instead of storing it, so it never gets out of date.
 */
public class OrderLine {

    // stores the product name typed by the employee
    private String productName;
    // stores the unit price in euros, using BigDecimal to avoid rounding errors
    private BigDecimal unitPrice;
    // stores how many units of the product were ordered
    private int quantity;

    /** creates an empty line; gson needs this constructor to read lines from the json file. */
    // hides the "never used" warning, since only gson calls this constructor (through reflection)
    @SuppressWarnings("unused")
    private OrderLine() {
    }

    /** creates a line with the given product name, unit price and quantity. */
    public OrderLine(String productName, BigDecimal unitPrice, int quantity) {
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    /** returns the product name. */
    public String getProductName() {
        return productName;
    }

    /** returns the unit price in euros. */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /** returns the quantity ordered. */
    public int getQuantity() {
        return quantity;
    }

    /** changes the quantity (used when the employee edits an order, fr5). */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** calculates the subtotal as unit price x quantity, rounded to cents (fr7). */
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    /** creates an independent copy of this line, used by Order.copy(). */
    OrderLine copy() {
        return new OrderLine(productName, unitPrice, quantity);
    }
}
