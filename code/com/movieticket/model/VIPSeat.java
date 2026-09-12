package com.movieticket.model;

/**
 * VIP tier seat. Pricing multiplier 2.0x.
 * Demonstrates Inheritance and Method Overriding.
 */
public class VIPSeat extends Seat {

    public VIPSeat(String seatId, char rowName, int seatNumber) {
        super(seatId, rowName, seatNumber, SeatType.VIP);
    }

    @Override
    public double calculatePrice(double baseShowPrice) {
        return baseShowPrice * SeatType.VIP.getPriceMultiplier();
    }

    @Override
    public String getPerks() {
        return "Motorized full-recliner, personal blanket, and complimentary popcorn & beverage.";
    }
}
