package com.hospital.labservice.exception;

public class InvalidLabOrderStatusException extends RuntimeException {
    public InvalidLabOrderStatusException(String message) {
        super(message);
    }
}
