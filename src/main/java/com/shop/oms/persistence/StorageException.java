package com.shop.oms.persistence;

/** signals that the orders file could not be read or written (nfr4). */
public class StorageException extends Exception {

    /** creates the exception with a readable message and the original error as its cause. */
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
