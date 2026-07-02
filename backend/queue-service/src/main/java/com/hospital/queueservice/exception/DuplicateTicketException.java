package com.hospital.queueservice.exception;

public class DuplicateTicketException extends RuntimeException {
    public DuplicateTicketException(Long appointmentId) {
        super("A queue ticket already exists for appointment ID: " + appointmentId);
    }
}
