package com.movieticket.exception;

/**
 * Thrown when booking validation fails (e.g., zero seats selected, invalid customer info, or expired show).
 */
public class InvalidBookingException extends MovieBookingException {
    public InvalidBookingException(String message) {
        super(message);
    }

    public InvalidBookingException(String message, Throwable cause) {
        super(message, cause);
    }
}
