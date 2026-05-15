package com.shopping.points.exception;

public class TransactionsNotFoundException extends RuntimeException {

    public TransactionsNotFoundException(Long customerId) {
        super("Transaction not found with for customerId: " + customerId);
    }
}