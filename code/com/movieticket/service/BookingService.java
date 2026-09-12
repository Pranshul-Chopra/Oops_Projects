package com.movieticket.service;

import com.movieticket.exception.InvalidBookingException;
import com.movieticket.exception.PaymentFailedException;
import com.movieticket.exception.SeatUnavailableException;
import com.movieticket.exception.ShowNotFoundException;
import com.movieticket.model.*;

import java.util.*;

/**
 * Core business service managing shows, seat bookings, cancellations, and payments.
 * Demonstrates Collections (HashMap, ArrayList), Method Overloading,
 * Dynamic Polymorphism, and Robust Exception Handling.
 */
public class BookingService {
    private final Map<String, Show> showsMap;
    private final Map<String, Booking> bookingsMap;
    private final List<Theatre> theatres;
    private final StorageService storageService;
    private final MovieService movieService;
    private int bookingSequence;

    public BookingService(StorageService storageService, MovieService movieService) {
        this.storageService = storageService;
        this.movieService = movieService;
        this.showsMap = new LinkedHashMap<>();
        this.bookingsMap = new LinkedHashMap<>();
        this.theatres = new ArrayList<>();
        this.bookingSequence = 1001;

        initializeTheatresAndShows();
        loadPersistedBookings();
    }

    /**
     * Reconstructs confirmed bookings and marks reserved seats on application startup.
     */
    private void loadPersistedBookings() {
        List<String[]> records = storageService.loadRawBookingRecords();
        for (String[] parts : records) {
            try {
                String bkgId = parts[0].trim();
                String custName = parts[1].trim();
                String showId = parts[2].trim();
                String movieTitle = parts[3].trim();
                String seatSummary = parts[4].trim();
                double amount = Double.parseDouble(parts[5].trim());
                String statusStr = parts[6].trim();
                String dateStr = parts[7].trim();

                // Advance bookingSequence to prevent duplicate IDs
                if (bkgId.startsWith("BKG-")) {
                    try {
                        int seq = Integer.parseInt(bkgId.replace("BKG-", ""));
                        if (seq >= bookingSequence) {
                            bookingSequence = seq + 1;
                        }
                    } catch (NumberFormatException ignored) {}
                }

                Show show = showsMap.get(showId.toUpperCase());
                if (show == null) continue;

                List<Seat> bookedSeats = new ArrayList<>();
                String[] seatArr = seatSummary.split(",");
                for (String sId : seatArr) {
                    Seat seat = show.getSeat(sId.trim());
                    if (seat != null) {
                        bookedSeats.add(seat);
                    }
                }

                BookingStatus status = "CANCELLED".equalsIgnoreCase(statusStr) ? BookingStatus.CANCELLED : BookingStatus.CONFIRMED;

                // If confirmed, mark seats as booked in the show!
                if (status == BookingStatus.CONFIRMED) {
                    for (Seat s : bookedSeats) {
                        s.setBooked(true);
                    }
                }

                Customer cust = new Customer("CUST-101", custName, "customer@example.com", "9876543210");
                Payment mockPay = new UPIPayment("PAY-STORED", amount, "persisted@bank");
                mockPay.setSuccessful(status == BookingStatus.CONFIRMED);

                Booking booking = new Booking(bkgId, cust, show, bookedSeats, mockPay, amount, status, dateStr);
                bookingsMap.put(bkgId, booking);

            } catch (Exception e) {
                System.err.println("Warning: Could not parse persisted booking record: " + e.getMessage());
            }
        }
    }

    /**
     * Initializes default theatres, auditoriums (screens), and show schedules.
     */
    private void initializeTheatresAndShows() {
        // Create Theatres
        Theatre t1 = new Theatre("T-101", "PVR INOX Director's Cut", "New Delhi", "Vasant Kunj Promenade");
        Theatre t2 = new Theatre("T-102", "Cinepolis VIP Grand", "Gurugram", "Ambience Mall, NH-8");

        // Create Screens
        Screen s1 = new Screen("SCR-01", "Audi 1 (IMAX)", "IMAX Laser 3D", 4, 6);
        Screen s2 = new Screen("SCR-02", "Audi 2 (Atmos)", "Dolby Atmos 4K", 4, 6);
        Screen s3 = new Screen("SCR-03", "Audi 1 (VIP)", "Dolby 7.1 Surround", 3, 5);

        t1.addScreen(s1);
        t1.addScreen(s2);
        t2.addScreen(s3);

        theatres.add(t1);
        theatres.add(t2);

        // Schedule Shows for available movies
        List<Movie> movies = movieService.getAllMovies();
        if (movies.size() >= 3) {
            Show show1 = new Show("SHW-101", movies.get(0), t1, s1, "11:00 AM", 250.0);
            Show show2 = new Show("SHW-102", movies.get(1), t1, s2, "02:30 PM", 280.0);
            Show show3 = new Show("SHW-103", movies.get(2), t1, s1, "06:15 PM", 320.0);
            Show show4 = new Show("SHW-104", movies.get(3 % movies.size()), t2, s3, "08:45 PM", 220.0);

            showsMap.put(show1.getShowId(), show1);
            showsMap.put(show2.getShowId(), show2);
            showsMap.put(show3.getShowId(), show3);
            showsMap.put(show4.getShowId(), show4);
        }
    }

    public List<Show> getAllShows() {
        return new ArrayList<>(showsMap.values());
    }

    /**
     * Flexible show lookup supporting 1-based index, Show ID (SHW-101), or Movie Title.
     */
    public Show getShow(String query) throws ShowNotFoundException {
        if (query == null || query.trim().isEmpty()) {
            throw new ShowNotFoundException("null");
        }
        String clean = query.trim().toUpperCase();

        // 1. Direct ID match
        if (showsMap.containsKey(clean)) {
            return showsMap.get(clean);
        }

        // 2. Numeric 1-based index (e.g. "1", "2")
        try {
            int index = Integer.parseInt(clean);
            List<Show> showList = getAllShows();
            if (index >= 1 && index <= showList.size()) {
                return showList.get(index - 1);
            }
        } catch (NumberFormatException ignored) {}

        // 3. Match by Movie title
        for (Show s : showsMap.values()) {
            if (s.getMovie().getTitle().equalsIgnoreCase(query.trim())
                    || s.getMovie().getTitle().toUpperCase().contains(clean)) {
                return s;
            }
        }

        throw new ShowNotFoundException(query);
    }

    public List<Show> getShowsForMovie(String movieIdOrTitle) {
        List<Show> list = new ArrayList<>();
        for (Show s : showsMap.values()) {
            if (s.getMovie().getMovieId().equalsIgnoreCase(movieIdOrTitle)
                    || s.getMovie().getTitle().equalsIgnoreCase(movieIdOrTitle)) {
                list.add(s);
            }
        }
        return list;
    }

    public List<Booking> getCustomerBookings(String customerName) {
        List<Booking> list = new ArrayList<>();
        for (Booking b : bookingsMap.values()) {
            if (b.getCustomer().getName().equalsIgnoreCase(customerName)) {
                list.add(b);
            }
        }
        return list;
    }

    /**
     * Calculates the total amount for a selection of seats.
     * Demonstrates Polymorphism: Each Seat subclass (VIP, Premium, Regular)
     * calculates its own price via dynamic dispatch.
     */
    public double calculateTotalAmount(Show show, List<String> seatIds) throws SeatUnavailableException {
        double total = 0.0;
        for (String seatId : seatIds) {
            Seat seat = show.getSeat(seatId);
            if (seat == null) {
                throw new SeatUnavailableException(seatId, "Seat " + seatId + " is invalid.");
            }
            // Dynamic Polymorphic Call: seat.calculatePrice()
            total += seat.calculatePrice(show.getBasePrice());
        }
        return total;
    }

    // --- Method Overloading (Compile-Time Polymorphism) ---

    /**
     * Overload 1: Standard booking without promo code.
     */
    public synchronized Booking createBooking(Customer customer, String showId, List<String> seatIds, Payment payment)
            throws ShowNotFoundException, SeatUnavailableException, InvalidBookingException, PaymentFailedException {
        return createBooking(customer, showId, seatIds, payment, null);
    }

    /**
     * Overload 2: Booking with promotional discount code.
     */
    public synchronized Booking createBooking(Customer customer, String showId, List<String> seatIds, Payment payment, String promoCode)
            throws ShowNotFoundException, SeatUnavailableException, InvalidBookingException, PaymentFailedException {

        if (customer == null) {
            throw new InvalidBookingException("Customer details cannot be empty.");
        }
        if (seatIds == null || seatIds.isEmpty()) {
            throw new InvalidBookingException("Please select at least one seat to book.");
        }
        if (payment == null) {
            throw new InvalidBookingException("A valid payment method must be provided.");
        }

        Show show = getShow(showId);

        // Pre-validate all seats availability
        List<Seat> selectedSeats = new ArrayList<>();
        for (String seatId : seatIds) {
            String cleanId = seatId.trim().toUpperCase();
            if (!show.isAvailable(cleanId)) {
                throw new SeatUnavailableException(cleanId);
            }
            selectedSeats.add(show.getSeat(cleanId));
        }

        // Calculate initial total
        double total = calculateTotalAmount(show, seatIds);

        // Apply promo code discount if provided
        if (promoCode != null && !promoCode.trim().isEmpty()) {
            if ("CINEMA20".equalsIgnoreCase(promoCode.trim())) {
                double discount = total * 0.20;
                total -= discount;
                System.out.printf(">> Promo code 'CINEMA20' applied! Saved Rs.%.2f%n", discount);
            } else if ("MOVIE50".equalsIgnoreCase(promoCode.trim())) {
                double discount = Math.min(50.0, total * 0.15);
                total -= discount;
                System.out.printf(">> Promo code 'MOVIE50' applied! Saved Rs.%.2f%n", discount);
            } else {
                System.out.println(">> Warning: Invalid promo code. Proceeding with standard price.");
            }
        }

        payment.setAmount(total);

        // Process payment polymorphically
        // If it throws PaymentFailedException, seats remain untouched
        payment.processPayment(total);

        // Reserve seats now that payment is confirmed
        for (Seat seat : selectedSeats) {
            show.reserveSeat(seat.getSeatId());
        }

        // Generate Booking
        String bookingId = "BKG-" + (bookingSequence++);
        Booking booking = new Booking(bookingId, customer, show, selectedSeats, payment, total);

        bookingsMap.put(bookingId, booking);
        customer.incrementBookingsCount();
        customer.addLoyaltyPoints((int) (total / 50)); // 1 point per 50 spent

        // Persist to disk
        storageService.appendBookingRecord(booking);
        storageService.saveTicketToFile(booking);

        return booking;
    }

    /**
     * Cancels an existing booking, frees seats, updates customer stats, and logs update.
     */
    public synchronized double cancelBooking(String bookingId) throws InvalidBookingException {
        if (bookingId == null || !bookingsMap.containsKey(bookingId.trim().toUpperCase())) {
            throw new InvalidBookingException("Booking with ID '" + bookingId + "' not found.");
        }

        Booking booking = bookingsMap.get(bookingId.trim().toUpperCase());
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new InvalidBookingException("Booking '" + bookingId + "' is already cancelled.");
        }

        double refund = booking.cancelBooking();
        storageService.rewriteAllBookings(new ArrayList<>(bookingsMap.values()));
        return refund;
    }

    public Booking getBooking(String bookingId) {
        if (bookingId == null) return null;
        return bookingsMap.get(bookingId.trim().toUpperCase());
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookingsMap.values());
    }

    public List<Theatre> getTheatres() {
        return Collections.unmodifiableList(theatres);
    }

    /**
     * Generates a revenue and booking analytics summary.
     */
    public void printRevenueReport() {
        double totalRevenue = 0.0;
        int activeCount = 0;
        int cancelledCount = 0;
        int totalSeatsSold = 0;

        for (Booking b : bookingsMap.values()) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                totalRevenue += b.getTotalAmount();
                activeCount++;
                totalSeatsSold += b.getBookedSeats().size();
            } else if (b.getStatus() == BookingStatus.CANCELLED) {
                cancelledCount++;
            }
        }

        System.out.println("\n=======================================================");
        System.out.println("            CINEMA REVENUE & AUDIT REPORT              ");
        System.out.println("=======================================================");
        System.out.printf("Total Shows Running      : %d%n", showsMap.size());
        System.out.printf("Total Bookings Processed : %d%n", bookingsMap.size());
        System.out.printf("Active Confirmed Bookings: %d%n", activeCount);
        System.out.printf("Cancelled Bookings       : %d%n", cancelledCount);
        System.out.printf("Total Seats Sold         : %d%n", totalSeatsSold);
        System.out.printf("Gross Confirmed Revenue  : Rs. %.2f%n", totalRevenue);
        System.out.println("=======================================================\n");
    }
}
