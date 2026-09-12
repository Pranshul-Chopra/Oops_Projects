package com.movieticket.exception;

/**
 * Thrown when a user attempts to select a seat that is already booked or does not exist.
 */
public class SeatUnavailableException extends MovieBookingException {
    private final String seatId;

    public SeatUnavailableException(String seatId) {
        super("Seat " + seatId + " is unavailable or already booked.");
        this.seatId = seatId;
    }

    public SeatUnavailableException(String seatId, String message) {
        super(message);
        this.seatId = seatId;
    }

    public String getSeatId() {
        return seatId;
    }
}
