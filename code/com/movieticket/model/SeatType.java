package com.movieticket.model;

/**
 * Enumeration of seat categories.
 */
public enum SeatType {
    REGULAR(1.0, "Standard Seat"),
    PREMIUM(1.5, "Premium Recliner with Extra Legroom"),
    VIP(2.0, "VIP Lounger with Complimentary Snacks");

    private final double priceMultiplier;
    private final String description;

    SeatType(double priceMultiplier, String description) {
        this.priceMultiplier = priceMultiplier;
        this.description = description;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    public String getDescription() {
        return description;
    }
}
