package com.hospital.pharmacyservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidDispenseStatusException extends RuntimeException {
    public InvalidDispenseStatusException(String message) {
        super(message);
    }
}
