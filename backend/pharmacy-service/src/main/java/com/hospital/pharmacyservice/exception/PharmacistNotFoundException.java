package com.hospital.pharmacyservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class PharmacistNotFoundException extends RuntimeException {
    public PharmacistNotFoundException(String message) {
        super(message);
    }
}
