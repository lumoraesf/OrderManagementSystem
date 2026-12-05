package com.shop.oms.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

/** tests the subtotal and total calculations of Order and OrderLine (fr7). */
class OrderTest {

    /** creates a BigDecimal from text, which keeps the exact number of decimals. */
    private static BigDecimal euros(String value) {
        return new BigDecimal(value);
    }

    /** checks that the order total is the sum of the line subtotals. */
    @Test
    @DisplayName("Order total is the sum of all line subtotals")
    void totalIsSumOfSubtotals() {
        // builds an order with three products of quantity 1
        Order order = new Order("1001", "Ana Silva");
        order.addLine(new OrderLine("Laptop", euros("899.99"), 1));
        order.addLine(new OrderLine("Keyboard", euros("49.90"), 1));
        order.addLine(new OrderLine("Monitor", euros("189.00"), 1));

        // expects 899.99 + 49.90 + 189.00
        assertEquals(euros("1138.89"), order.getTotal());
    }

    /** checks that a subtotal multiplies the unit price by the quantity. */
    @Test
    @DisplayName("Line subtotal multiplies unit price by quantity")
    void subtotalUsesQuantity() {
        OrderLine line = new OrderLine("Keyboard", euros("49.90"), 3);

        assertEquals(euros("149.70"), line.getSubtotal());
    }

    /** checks the total of an order with several products and different quantities. */
    @Test
    @DisplayName("Total is correct with several products and different quantities")
    void totalWithMultipleQuantities() {
        Order order = new Order("1002", "Bruno Costa");
        order.addLine(new OrderLine("Monitor", euros("189.00"), 2));   // adds 378.00
        order.addLine(new OrderLine("Mouse", euros("19.99"), 3));      // adds 59.97
        order.addLine(new OrderLine("USB cable", euros("4.50"), 10));  // adds 45.00

        assertEquals(euros("482.97"), order.getTotal());
    }

    /** checks that decimal prices give exact totals, without floating-point errors. */
    @Test
    @DisplayName("Decimal prices give exact totals (no floating-point errors)")
    void decimalPricesAreExact() {
        // uses 3 x 0.10, which gives 0.30000000000000004 with double
        Order order = new Order("1003", "Carla Dias");
        order.addLine(new OrderLine("Pen", euros("0.10"), 3));

        assertEquals(euros("0.30"), order.getTotal());
    }

    /** checks that changing a quantity changes the total too. */
    @Test
    @DisplayName("Changing a quantity updates the total")
    void changingQuantityUpdatesTotal() {
        Order order = new Order("1004", "Diogo Reis");
        OrderLine line = new OrderLine("Laptop", euros("899.99"), 1);
        order.addLine(line);

        // changes the quantity from 1 to 2
        line.setQuantity(2);

        assertEquals(euros("1799.98"), order.getTotal());
    }

    /** checks that an order without products has a total of 0.00. */
    @Test
    @DisplayName("An order without products has a total of 0.00")
    void emptyOrderTotalIsZero() {
        assertEquals(euros("0.00"), new Order("1005", "Eva Lima").getTotal());
    }

    /** checks that editing a copy never changes the original order. */
    @Test
    @DisplayName("copy() is independent: editing the copy does not change the original")
    void copyIsIndependent() {
        Order original = new Order("1006", "Filipe Rocha");
        original.addLine(new OrderLine("Monitor", euros("189.00"), 1));

        // changes the name, a quantity and the products of the copy
        Order copy = original.copy();
        copy.setCustomerName("Someone else");
        copy.getLines().get(0).setQuantity(5);
        copy.addLine(new OrderLine("Mouse", euros("19.99"), 1));

        // expects the original to be exactly as before
        assertNotSame(original, copy);
        assertEquals("Filipe Rocha", original.getCustomerName());
        assertEquals(1, original.getLines().size());
        assertEquals(1, original.getLines().get(0).getQuantity());
        assertEquals(euros("189.00"), original.getTotal());
    }
}
