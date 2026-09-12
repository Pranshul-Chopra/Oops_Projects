package com.movieticket.model;

/**
 * Customer class representing a movie-goer.
 * Demonstrates Inheritance from User, Encapsulation, and Method Overriding.
 */
public class Customer extends User {
    private int loyaltyPoints;
    private int totalBookingsCount;

    public Customer() {
        super();
        this.loyaltyPoints = 0;
        this.totalBookingsCount = 0;
    }

    public Customer(String userId, String name, String email, String phoneNumber) {
        super(userId, name, email, phoneNumber);
        this.loyaltyPoints = 50; // Welcome reward points
        this.totalBookingsCount = 0;
    }

    public Customer(String userId, String name, String email, String phoneNumber, int loyaltyPoints) {
        super(userId, name, email, phoneNumber);
        this.loyaltyPoints = loyaltyPoints;
        this.totalBookingsCount = 0;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void addLoyaltyPoints(int points) {
        if (points > 0) {
            this.loyaltyPoints += points;
        }
    }

    public boolean redeemLoyaltyPoints(int points) {
        if (points > 0 && this.loyaltyPoints >= points) {
            this.loyaltyPoints -= points;
            return true;
        }
        return false;
    }

    public int getTotalBookingsCount() {
        return totalBookingsCount;
    }

    public void incrementBookingsCount() {
        this.totalBookingsCount++;
    }

    // Method Overriding (Runtime Polymorphism)
    @Override
    public void displayProfile() {
        String reset = "\u001B[0m";
        String cyan = "\u001B[96m";
        String bold = "\u001B[1m";
        String yellow = "\u001B[93m";
        String green = "\u001B[92m";

        System.out.println("\n" + cyan + "  Customer Profile" + reset);
        System.out.println("  -------------------------------------------------");
        System.out.println("  User ID        : " + bold + getUserId() + reset);
        System.out.println("  Customer Name  : " + bold + getName() + reset);
        System.out.println("  Email Address  : " + getEmail());
        System.out.println("  Phone Number   : " + getPhoneNumber());
        System.out.println("  Loyalty Points : " + yellow + bold + loyaltyPoints + " pts" + reset);
        System.out.println("  Total Bookings : " + green + bold + totalBookingsCount + reset);
        System.out.println("  -------------------------------------------------");
    }
}
