package com.movieticket.model;

/**
 * Premium tier seat. Pricing multiplier 1.5x.
 * Demonstrates Inheritance and Method Overriding.
 */
public class PremiumSeat extends Seat {

    public PremiumSeat(String seatId, char rowName, int seatNumber) {
        super(seatId, rowName, seatNumber, SeatType.PREMIUM);
    }

    @Override
    public double calculatePrice(double baseShowPrice) {
        return baseShowPrice * SeatType.PREMIUM.getPriceMultiplier();
    }

    @Override
    public String getPerks() {
        return "Pushback leather rocker with extended legroom and cup holder.";
    }
}
