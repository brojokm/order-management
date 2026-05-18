package com.oms.exception;

public final class OrderNotReadyException extends RuntimeException {

    public OrderNotReadyException(String message) {
        super(message);
    }
}
