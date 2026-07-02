package com.hospital.queueservice.exception;

public class NoWaitingTicketException extends RuntimeException {
    public NoWaitingTicketException(Long doctorId) {
        super("No waiting tickets in the queue for doctor ID: " + doctorId);
    }
}
