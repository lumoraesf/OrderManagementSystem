package com.shop.oms.service;

import com.shop.oms.model.Order;
import com.shop.oms.model.OrderLine;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** tests the input rules of OrderValidator (nfr3). */
class OrderValidatorTest {

    // creates one validator shared by all tests, since it has no state
    private final OrderValidator validator = new OrderValidator();

    /** checks that valid text is accepted and converted to the right values. */
    @Test
    @DisplayName("Valid product data is accepted and converted")
    void validLineIsAccepted() throws ValidationException {
        // types the name with extra spaces to check that they are removed
        OrderLine line = validator.parseLine("  Laptop ", "899.99", "2");

        assertEquals("Laptop", line.getProductName());
        assertEquals(new BigDecimal("899.99"), line.getUnitPrice());
        assertEquals(2, line.getQuantity());
    }

    /** checks that a price written with a decimal comma is accepted. */
    @Test
    @DisplayName("A decimal comma is accepted for the price (19,99)")
    void decimalCommaIsAccepted() throws ValidationException {
        assertEquals(new BigDecimal("19.99"), validator.parseLine("Mouse", "19,99", "1").getUnitPrice());
    }

    /** checks that a free item with price 0 is allowed. */
    @Test
    @DisplayName("A price of 0.00 is allowed (free item)")
    void zeroPriceIsAllowed() {
        assertDoesNotThrow(() -> validator.parseLine("Gift bag", "0", "1"));
    }

    /** checks that a negative price is rejected with a clear message. */
    @Test
    @DisplayName("Invalid price: negative")
    void negativePriceIsRejected() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> validator.parseLine("Laptop", "-10", "1"));
        assertEquals("The price cannot be negative.", e.getMessage());
    }

    /** checks that prices that are not numbers are rejected (runs once per value). */
    @ParameterizedTest(name = "Invalid price: \"{0}\"")
    @ValueSource(strings = {"abc", "12.3.4", "€10"})
    void nonNumericPriceIsRejected(String price) {
        assertThrows(ValidationException.class, () -> validator.parseLine("Laptop", price, "1"));
    }

    /** checks that zero, negative, decimal, text and empty quantities are rejected (runs once per value). */
    @ParameterizedTest(name = "Invalid quantity: \"{0}\"")
    @ValueSource(strings = {"0", "-3", "2.5", "two", ""})
    void invalidQuantityIsRejected(String quantity) {
        assertThrows(ValidationException.class, () -> validator.parseLine("Laptop", "10", quantity));
    }

    /** checks that empty product name, price and quantity are rejected. */
    @Test
    @DisplayName("Empty required fields are rejected")
    void emptyFieldsAreRejected() {
        assertThrows(ValidationException.class, () -> validator.parseLine("  ", "10", "1"));
        assertThrows(ValidationException.class, () -> validator.parseLine("Laptop", "", "1"));
        assertThrows(ValidationException.class, () -> validator.parseLine("Laptop", "10", null));
    }

    /** checks that an order without products, id or customer name can't be saved. */
    @Test
    @DisplayName("An order needs an ID, a customer name and at least one product")
    void incompleteOrdersAreRejected() {
        // builds one incomplete order for each missing piece of data
        Order noProducts = new Order("1001", "Ana Silva");
        Order noId = new Order(" ", "Ana Silva");
        noId.addLine(new OrderLine("Mouse", new BigDecimal("19.99"), 1));
        Order noCustomer = new Order("1001", "");
        noCustomer.addLine(new OrderLine("Mouse", new BigDecimal("19.99"), 1));

        assertThrows(ValidationException.class, () -> validator.validateOrder(noProducts));
        assertThrows(ValidationException.class, () -> validator.validateOrder(noId));
        assertThrows(ValidationException.class, () -> validator.validateOrder(noCustomer));
    }

    /** checks that validateOrder catches a quantity that was changed to 0 after the line was added. */
    @Test
    @DisplayName("validateOrder rejects a line whose quantity was changed to 0")
    void zeroQuantityInOrderIsRejected() {
        Order order = new Order("1001", "Ana Silva");
        OrderLine line = new OrderLine("Mouse", new BigDecimal("19.99"), 1);
        order.addLine(line);
        // changes the quantity directly, skipping parseLine
        line.setQuantity(0);

        assertThrows(ValidationException.class, () -> validator.validateOrder(order));
    }
}
