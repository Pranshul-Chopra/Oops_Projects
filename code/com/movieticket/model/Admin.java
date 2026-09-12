package com.movieticket.model;

/**
 * Admin class representing a theatre administrator/manager.
 * Demonstrates Inheritance from User and Method Overriding.
 */
public class Admin extends User {
    private String adminRole;
    private String department;

    public Admin() {
        super("ADM-001", "Theatre Administrator", "admin@cinemax.com", "9876543210");
        this.adminRole = "Operations Manager";
        this.department = "Cinema Operations";
    }

    public Admin(String userId, String name, String email, String phoneNumber, String adminRole, String department) {
        super(userId, name, email, phoneNumber);
        this.adminRole = adminRole;
        this.department = department;
    }

    public String getAdminRole() {
        return adminRole;
    }

    public void setAdminRole(String adminRole) {
        this.adminRole = adminRole;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public void displayProfile() {
        String reset = "\u001B[0m";
        String cyan = "\u001B[96m";
        String bold = "\u001B[1m";
        String yellow = "\u001B[93m";

        System.out.println("\n" + cyan + "  Administrator Profile" + reset);
        System.out.println("  -------------------------------------------------");
        System.out.println("  Admin ID    : " + bold + getUserId() + reset);
        System.out.println("  Name        : " + bold + getName() + reset);
        System.out.println("  Role        : " + yellow + adminRole + reset);
        System.out.println("  Department  : " + department);
        System.out.println("  Email       : " + getEmail());
        System.out.println("  Contact     : " + getPhoneNumber());
        System.out.println("  -------------------------------------------------");
    }
}
