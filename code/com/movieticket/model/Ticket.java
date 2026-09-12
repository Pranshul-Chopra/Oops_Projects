package com.movieticket.model;

import com.movieticket.interfaces.Displayable;
import java.util.List;

/**
 * Ticket entity generated upon confirmed booking.
 * Formats printable movie ticket receipts.
 * Demonstrates Encapsulation and Displayable interface implementation.
 */
public class Ticket implements Displayable {
    private String ticketId;
    private String bookingId;
    private String customerName;
    private String movieTitle;
    private String theatreName;
    private String screenName;
    private String showTime;
    private List<String> seatIds;
    private double totalAmount;
    private String issueDate;
    private String status; // "ACTIVE", "CANCELLED"

    public Ticket(String ticketId, String bookingId, String customerName, String movieTitle,
                  String theatreName, String screenName, String showTime,
                  List<String> seatIds, double totalAmount, String issueDate) {
        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.movieTitle = movieTitle;
        this.theatreName = theatreName;
        this.screenName = screenName;
        this.showTime = showTime;
        this.seatIds = seatIds;
        this.totalAmount = totalAmount;
        this.issueDate = issueDate;
        this.status = "ACTIVE";
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getTheatreName() {
        return theatreName;
    }

    public String getScreenName() {
        return screenName;
    }

    public String getShowTime() {
        return showTime;
    }

    public List<String> getSeatIds() {
        return seatIds;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFormattedTicket() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n+-------------------------------------------------------------+\n");
        sb.append("                  CINEMAX TICKET RECEIPT                       \n");
        sb.append("+-------------------------------------------------------------+\n");
        sb.append(String.format(" Ticket ID    : %-22s Status    : %s\n", ticketId, status));
        sb.append(String.format(" Booking Ref  : %-22s Issued At : %s\n", bookingId, issueDate));
        sb.append("---------------------------------------------------------------\n");
        sb.append(String.format(" Movie Title  : %s\n", movieTitle));
        sb.append(String.format(" Cinema Venue : %s\n", theatreName));
        sb.append(String.format(" Screen       : %-22s Show Time : %s\n", screenName, showTime));
        sb.append(String.format(" Guest Name   : %s\n", customerName));
        sb.append(String.format(" Seats Booked : %s (%d seat(s))\n", String.join(", ", seatIds), seatIds.size()));
        sb.append(String.format(" Total Amount : Rs. %.2f\n", totalAmount));
        sb.append("---------------------------------------------------------------\n");
        sb.append(" Gate Entry   : Present this booking reference at entry gate. \n");
        sb.append(" Code         : CX-" + ticketId + "-" + Math.abs(bookingId.hashCode() % 10000) + "\n");
        sb.append("+-------------------------------------------------------------+\n");
        return sb.toString();
    }

    @Override
    public void displayDetails() {
        String statusColor = "ACTIVE".equalsIgnoreCase(status) ? "\u001B[92m" : "\u001B[91m";
        String reset = "\u001B[0m";
        String cyan = "\u001B[96m";
        String yellow = "\u001B[93m";
        String bold = "\u001B[1m";

        System.out.println("\n" + cyan + "+-------------------------------------------------------------+" + reset);
        System.out.println("                 " + bold + yellow + "CINEMAX TICKET RECEIPT" + reset);
        System.out.println(cyan + "+-------------------------------------------------------------+" + reset);
        System.out.printf("  Ticket ID    : %s%-20s%s Status    : %s[%s]%s%n",
                bold, ticketId, reset, statusColor + bold, status, reset);
        System.out.printf("  Booking Ref  : %-20s Issued At : %s%n", bookingId, issueDate);
        System.out.println(cyan + "  -----------------------------------------------------------" + reset);
        System.out.printf("  Movie Title  : %s%s%s%n", bold + yellow, movieTitle, reset);
        System.out.printf("  Cinema Venue : %s%n", theatreName);
        System.out.printf("  Auditorium   : %-20s Show Time : %s%s%s%n", screenName, bold, showTime, reset);
        System.out.printf("  Guest Name   : %s%n", customerName);
        System.out.printf("  Seats Booked : %s%s%s (%d seat(s))%n",
                bold + "\u001B[92m", String.join(", ", seatIds), reset, seatIds.size());
        System.out.printf("  Total Amount : %sRs. %.2f%s%n", bold + yellow, totalAmount, reset);
        System.out.println(cyan + "  -----------------------------------------------------------" + reset);
        System.out.println("  Entry Notice : Present booking ref at entry gate for access.");
        System.out.println("  Auth Code    : " + "\u001B[90mCX-" + ticketId + "-" + Math.abs(bookingId.hashCode() % 10000) + reset);
        System.out.println(cyan + "+-------------------------------------------------------------+" + reset);
    }

    @Override
    public String toString() {
        return String.format("Ticket[%s | %s | %s | Seats: %s | Status: %s]",
                ticketId, movieTitle, showTime, String.join(",", seatIds), status);
    }
}
