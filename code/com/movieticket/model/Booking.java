package com.movieticket.model;

import com.movieticket.interfaces.Displayable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking entity managing the lifecycle of a movie reservation.
 * Demonstrates Association, Composition, and State Management.
 */
public class Booking implements Displayable {
    private String bookingId;
    private Customer customer;
    private Show show;
    private List<Seat> bookedSeats;
    private Payment payment;
    private double totalAmount;
    private BookingStatus status;
    private String bookingTime;
    private Ticket ticket;

    public Booking(String bookingId, Customer customer, Show show, List<Seat> bookedSeats, Payment payment, double totalAmount) {
        this(bookingId, customer, show, bookedSeats, payment, totalAmount, BookingStatus.CONFIRMED,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
    }

    public Booking(String bookingId, Customer customer, Show show, List<Seat> bookedSeats, Payment payment, double totalAmount, BookingStatus status, String bookingTime) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.show = show;
        this.bookedSeats = new ArrayList<>(bookedSeats);
        this.payment = payment;
        this.totalAmount = totalAmount;
        this.status = status;
        this.bookingTime = bookingTime;

        List<String> seatLabels = new ArrayList<>();
        for (Seat s : bookedSeats) {
            seatLabels.add(s.getSeatId());
        }

        String ticketId = "TKT-" + bookingId.replace("BKG-", "");
        this.ticket = new Ticket(ticketId, bookingId, customer.getName(),
                show.getMovie().getTitle(), show.getTheatre().getName(),
                show.getScreen().getScreenName(), show.getShowTime(),
                seatLabels, totalAmount, bookingTime);
        if (status == BookingStatus.CANCELLED) {
            this.ticket.setStatus("CANCELLED");
        }
    }

    /**
     * Cancels this booking, frees up reserved seats in the show, and marks ticket as cancelled.
     * @return Refund amount processed
     */
    public double cancelBooking() {
        if (status != BookingStatus.CONFIRMED) {
            return 0.0;
        }

        // Release seats back to the show
        for (Seat seat : bookedSeats) {
            show.releaseSeat(seat.getSeatId());
        }

        this.status = BookingStatus.CANCELLED;
        if (this.ticket != null) {
            this.ticket.setStatus("CANCELLED");
        }

        // Apply a small cancellation fee (e.g. 10% fee, 90% refund)
        double refundAmount = totalAmount * 0.90;
        return refundAmount;
    }

    public String getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Show getShow() {
        return show;
    }

    public List<Seat> getBookedSeats() {
        return bookedSeats;
    }

    public Payment getPayment() {
        return payment;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public String getBookingTime() {
        return bookingTime;
    }

    public Ticket getTicket() {
        return ticket;
    }

    @Override
    public void displayDetails() {
        System.out.printf("[%s] Customer: %-15s | Movie: %-18s | Seats: %-10s | Total: Rs.%-7.2f | Status: %s%n",
                bookingId, customer.getName(), show.getMovie().getTitle(),
                getSeatSummary(), totalAmount, status);
    }

    public String getSeatSummary() {
        List<String> list = new ArrayList<>();
        for (Seat s : bookedSeats) {
            list.add(s.getSeatId());
        }
        return String.join(",", list);
    }

    @Override
    public String toString() {
        return String.format("Booking[%s | %s | %s | %s]",
                bookingId, customer.getName(), show.getMovie().getTitle(), status);
    }
}
