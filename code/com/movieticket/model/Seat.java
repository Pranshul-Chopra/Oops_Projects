package com.movieticket.model;

import com.movieticket.interfaces.Displayable;

/**
 * Abstract class representing a generic seat in a screen.
 * Demonstrates Abstraction, Encapsulation, and Polymorphism.
 */
public abstract class Seat implements Displayable {
    private String seatId;      // e.g. "A1", "B4"
    private char rowName;       // e.g. 'A', 'B'
    private int seatNumber;     // e.g. 1, 2, 3
    private SeatType seatType;
    private boolean isBooked;

    public Seat() {
        this.seatId = "A1";
        this.rowName = 'A';
        this.seatNumber = 1;
        this.seatType = SeatType.REGULAR;
        this.isBooked = false;
    }

    public Seat(String seatId, char rowName, int seatNumber, SeatType seatType) {
        this.seatId = seatId;
        this.rowName = rowName;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.isBooked = false;
    }

    // Abstract method to be overridden polymorphically
    public abstract double calculatePrice(double baseShowPrice);

    // Abstract method describing perks included with the seat tier
    public abstract String getPerks();

    public String getSeatId() {
        return seatId;
    }

    public void setSeatId(String seatId) {
        this.seatId = seatId;
    }

    public char getRowName() {
        return rowName;
    }

    public void setRowName(char rowName) {
        this.rowName = rowName;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public SeatType getSeatType() {
        return seatType;
    }

    public void setSeatType(SeatType seatType) {
        this.seatType = seatType;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    @Override
    public void displayDetails() {
        System.out.printf("[%s] Type: %-8s | Status: %s | Perks: %s%n",
                seatId, seatType, (isBooked ? "BOOKED" : "AVAILABLE"), getPerks());
    }

    @Override
    public String toString() {
        return String.format("%s (%s - %s)", seatId, seatType, isBooked ? "X" : "Available");
    }
}
