package com.movieticket.interfaces;

import com.movieticket.exception.SeatUnavailableException;

/**
 * Interface representing bookable entertainment entities.
 * Defines contracts for reserving, releasing, and inspecting seat states.
 */
public interface Bookable {
    boolean reserveSeat(String seatNumber) throws SeatUnavailableException;
    boolean releaseSeat(String seatNumber);
    boolean isAvailable(String seatNumber);
    void displaySeatLayout();
}
