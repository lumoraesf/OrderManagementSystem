package com.shop.oms.service;

/** signals that the data typed by the employee breaks a business rule (nfr3). */
public class ValidationException extends Exception {

    /** creates the exception with a message that can be shown to the employee. */
    public ValidationException(String message) {
        super(message);
    }
}
