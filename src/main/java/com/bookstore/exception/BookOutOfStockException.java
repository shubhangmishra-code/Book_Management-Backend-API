package com.bookstore.exception;

public class BookOutOfStockException extends RuntimeException {
    public BookOutOfStockException(String message) {
        super(message);
    }

    public BookOutOfStockException(String message, Throwable cause) {
        super(message, cause);
    }
}
