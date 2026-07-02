package com.hospital.queueservice.exception;

public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(Long id) {
        super("Queue ticket not found with id: " + id);
    }
}
