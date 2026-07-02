package com.hospital.billingservice.exception;

public class InvalidInvoiceStatusException extends RuntimeException {
    public InvalidInvoiceStatusException(String message) {
        super(message);
    }
}
