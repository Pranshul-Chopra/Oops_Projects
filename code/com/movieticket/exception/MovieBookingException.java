package com.movieticket.exception;

/**
 * Base custom exception for all Movie Ticket Booking System exceptions.
 * Demonstrates user-defined exception hierarchy.
 */
public class MovieBookingException extends Exception {
    public MovieBookingException(String message) {
        super(message);
    }

    public MovieBookingException(String message, Throwable cause) {
        super(message, cause);
    }
}
