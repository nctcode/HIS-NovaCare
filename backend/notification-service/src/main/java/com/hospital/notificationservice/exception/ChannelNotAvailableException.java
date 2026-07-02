package com.hospital.notificationservice.exception;

public class ChannelNotAvailableException extends RuntimeException {
    public ChannelNotAvailableException(String message) {
        super(message);
    }
}
