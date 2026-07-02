package com.hospital.billingservice.exception;

public class InsufficientDepositException extends RuntimeException {
    public InsufficientDepositException(String message) {
        super(message);
    }
}
