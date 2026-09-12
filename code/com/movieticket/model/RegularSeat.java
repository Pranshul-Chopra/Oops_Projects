package com.movieticket.model;

/**
 * Regular tier seat. Standard pricing multiplier of 1.0x.
 * Demonstrates Inheritance and Method Overriding.
 */
public class RegularSeat extends Seat {

    public RegularSeat(String seatId, char rowName, int seatNumber) {
        super(seatId, rowName, seatNumber, SeatType.REGULAR);
    }

    @Override
    public double calculatePrice(double baseShowPrice) {
        return baseShowPrice * SeatType.REGULAR.getPriceMultiplier();
    }

    @Override
    public String getPerks() {
        return "Standard comfortable cinema chair.";
    }
}
