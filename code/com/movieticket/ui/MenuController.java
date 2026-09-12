package com.movieticket.ui;

import com.movieticket.exception.*;
import com.movieticket.model.*;
import com.movieticket.service.BookingService;
import com.movieticket.service.MovieService;
import com.movieticket.service.StorageService;
import com.movieticket.util.ConsoleColor;

import java.util.*;

import static com.movieticket.util.ConsoleColor.*;

/**
 * Highly interactive Console UI controller with clean ANSI color styling.
 * Free of excessive repeating characters (like === or ||| or !!!), focusing on
 * clear typography, color hierarchy, and structured layout.
 */
public class MenuController {
    private final Scanner scanner;
    private final MovieService movieService;
    private final BookingService bookingService;
    private final StorageService storageService;
    private Customer currentCustomer;
    private final Admin admin;

    public MenuController(MovieService movieService, BookingService bookingService, StorageService storageService) {
        this.scanner = new Scanner(System.in);
        this.movieService = movieService;
        this.bookingService = bookingService;
        this.storageService = storageService;

        // Default active user session
        this.currentCustomer = new Customer("CUST-101", "Pranshul Chopra", "pranshul@example.com", "9876543210", 120);
        this.admin = new Admin("ADM-999", "Chief Cinema Manager", "manager@cinemax.com", "9123456780", "Senior Theatre Director", "Exhibition & Operations");
    }

    public void start() {
        printBanner();
        boolean running = true;

        while (running) {
            printMainMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = prompt(cyan("Enter your choice (1-8): "));

            switch (choice.trim()) {
                case "1":
                    handleViewShowsAndMovies();
                    break;
                case "2":
                    handleSearchMovies();
                    break;
                case "3":
                    handleBookTickets(null);
                    break;
                case "4":
                    handleViewBookingAndTicket();
                    break;
                case "5":
                    handleCancelBooking();
                    break;
                case "6":
                    handleCustomerProfile();
                    break;
                case "7":
                    handleAdminMenu();
                    break;
                case "8":
                    System.out.println("\n  " + green("Thank you for choosing Cinemax Entertainment. Have a wonderful day!"));
                    System.out.println();
                    running = false;
                    break;
                default:
                    System.out.println("\n  " + red("Invalid option. Please enter a number between 1 and 8."));
            }
            if (running && scanner.hasNextLine()) {
                pause();
            }
        }
    }

    private void printBanner() {
        System.out.println();
        System.out.println("  " + bold(cyan("CINEMAX ENTERTAINMENT")) + "  " + dim("Movie Ticket Booking System"));
        System.out.println("  " + dim("Object-Oriented Programming Java Architecture"));
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("  " + bold(cyan("MAIN MENU")));
        System.out.println("  " + dim("---------------------------------------------------------------"));
        System.out.println("  " + yellow("[1]") + "  " + bold("Explore Movies & Shows") + "      " + dim("Browse catalog & schedules"));
        System.out.println("  " + yellow("[2]") + "  " + bold("Search Movies") + "               " + dim("Filter by title, genre, rating"));
        System.out.println("  " + yellow("[3]") + "  " + bold("Book Tickets") + "                " + dim("Interactive seat matrix & checkout"));
        System.out.println("  " + yellow("[4]") + "  " + bold("View My Bookings") + "            " + dim("Inspect & print ticket slips"));
        System.out.println("  " + yellow("[5]") + "  " + bold("Cancel Ticket") + "               " + dim("Release seats & process refund"));
        System.out.println("  " + yellow("[6]") + "  " + bold("Customer Profile") + "            " + dim("View rewards & loyalty points"));
        System.out.println("  " + yellow("[7]") + "  " + bold("Administrator Portal") + "        " + dim("Revenue reports & catalog management"));
        System.out.println("  " + yellow("[8]") + "  " + bold("Exit Application"));
        System.out.println("  " + dim("---------------------------------------------------------------"));
    }

    // =========================================================================
    // 1. VIEW MOVIES & NOW SHOWING SCHEDULES
    // =========================================================================
    private void handleViewShowsAndMovies() {
        System.out.println();
        System.out.println("  " + bold(cyan("NOW SHOWING MOVIES")));
        System.out.println("  " + dim("---------------------------------------------------------------"));
        List<Movie> movies = movieService.getAllMovies();
        for (int i = 0; i < movies.size(); i++) {
            Movie m = movies.get(i);
            System.out.printf("  %s %s%-20s%s  Genre: %-10s  Lang: %-7s  %s  %s%.1f★%s [%s]%n",
                    yellow("[" + (i + 1) + "]"),
                    BOLD, m.getTitle(), RESET,
                    m.getGenre(), m.getLanguage(),
                    m.getFormattedDuration(),
                    YELLOW, m.getRating(), RESET,
                    m.getCertification());
        }
        System.out.println("  " + dim("---------------------------------------------------------------"));
        System.out.println("  Options: " + yellow("[1-" + movies.size() + "]") + " View details & book  "
                + yellow("[A]") + " View all showtimes  " + yellow("[0]") + " Return");

        String sel = prompt("  Select option: ");
        if (sel.equalsIgnoreCase("0") || sel.isEmpty()) {
            return;
        }

        if (sel.equalsIgnoreCase("A")) {
            displayAllShowsTable();
            String bookChoice = prompt("\n  Enter Show Number or ID to book (or 0 to return): ");
            if (!bookChoice.equals("0") && !bookChoice.isEmpty()) {
                handleBookTickets(bookChoice);
            }
            return;
        }

        try {
            int movieIndex = Integer.parseInt(sel.trim());
            if (movieIndex >= 1 && movieIndex <= movies.size()) {
                Movie selectedMovie = movies.get(movieIndex - 1);
                displayMovieDetailsAndShows(selectedMovie);
            } else {
                System.out.println("  " + red("Invalid movie selection."));
            }
        } catch (NumberFormatException e) {
            System.out.println("  " + red("Please enter a valid number or option."));
        }
    }

    private void displayMovieDetailsAndShows(Movie movie) {
        System.out.println();
        System.out.println("  " + bold(cyan("MOVIE DETAILS")));
        System.out.println("  " + dim("-------------------------------------------------"));
        System.out.println("  Title         : " + bold(movie.getTitle()));
        System.out.println("  Genre         : " + movie.getGenre());
        System.out.println("  Language      : " + movie.getLanguage());
        System.out.println("  Duration      : " + movie.getFormattedDuration() + " (" + movie.getDurationMinutes() + " mins)");
        System.out.println("  IMDb Rating   : " + yellow(movie.getRating() + " / 10.0 ★"));
        System.out.println("  Certification : " + movie.getCertification());
        System.out.println("  " + dim("-------------------------------------------------"));

        List<Show> movieShows = bookingService.getShowsForMovie(movie.getMovieId());
        if (movieShows.isEmpty()) {
            movieShows = bookingService.getShowsForMovie(movie.getTitle());
        }

        System.out.println("\n  " + bold("Available Shows for '" + movie.getTitle() + "':"));
        if (movieShows.isEmpty()) {
            System.out.println("  " + dim("(No active scheduled shows for this title at the moment.)"));
            return;
        }

        for (int i = 0; i < movieShows.size(); i++) {
            Show s = movieShows.get(i);
            System.out.printf("  %s %s at %-8s  Screen: %-12s  Base: %sRs.%.0f%s  Open: %s%d/%d%s%n",
                    yellow("[" + (i + 1) + "]"),
                    cyan(s.getShowId()), s.getShowTime(), s.getScreen().getScreenName(),
                    YELLOW, s.getBasePrice(), RESET,
                    BRIGHT_GREEN, s.getAvailableSeatCount(), s.getSeatMap().size(), RESET);
        }

        String choice = prompt("\n  Enter show number [1-" + movieShows.size() + "] to book now (or 0 to return): ");
        try {
            int showIdx = Integer.parseInt(choice.trim());
            if (showIdx >= 1 && showIdx <= movieShows.size()) {
                Show chosenShow = movieShows.get(showIdx - 1);
                executeBookingWorkflow(chosenShow);
            }
        } catch (NumberFormatException ignored) {}
    }

    private void displayAllShowsTable() {
        System.out.println();
        System.out.println("  " + bold(cyan("ALL UPCOMING SHOWS")));
        System.out.println("  " + dim("---------------------------------------------------------------------------------"));
        List<Show> shows = bookingService.getAllShows();
        for (int i = 0; i < shows.size(); i++) {
            Show s = shows.get(i);
            System.out.printf("  %s  ID: %-8s  %-18s  Time: %-8s  Format: %-14s  Base: %sRs.%-4.0f%s  Open: %s%d/%d%s%n",
                    yellow("[" + (i + 1) + "]"),
                    cyan(s.getShowId()),
                    bold(s.getMovie().getTitle()),
                    s.getShowTime(),
                    s.getScreen().getScreenName(),
                    YELLOW, s.getBasePrice(), RESET,
                    BRIGHT_GREEN, s.getAvailableSeatCount(), s.getSeatMap().size(), RESET);
        }
        System.out.println("  " + dim("---------------------------------------------------------------------------------"));
    }

    // =========================================================================
    // 2. SEARCH MOVIES
    // =========================================================================
    private void handleSearchMovies() {
        System.out.println();
        System.out.println("  " + bold(cyan("SEARCH MOVIES")));
        System.out.println("  " + dim("---------------------------------------------------------------"));
        System.out.println("  " + yellow("[1]") + " Search by Title (e.g. Inception, Dark Knight)");
        System.out.println("  " + yellow("[2]") + " Search by Genre (e.g. Action, Sci-Fi, Drama)");
        System.out.println("  " + yellow("[3]") + " Search by Language (e.g. English, Hindi, Telugu)");
        System.out.println("  " + yellow("[4]") + " Filter by Minimum Rating (e.g. 8.0, 8.5)");
        System.out.println("  " + yellow("[5]") + " Multi-criteria Search (Genre and Language)");
        System.out.println("  " + yellow("[0]") + " Back to Main Menu");
        System.out.println("  " + dim("---------------------------------------------------------------"));

        String subChoice = prompt("  Select filter (0-5): ");
        if ("0".equals(subChoice.trim()) || subChoice.isEmpty()) return;

        List<Movie> results = new ArrayList<>();
        switch (subChoice.trim()) {
            case "1":
                String title = prompt("  Enter title keyword: ");
                results = movieService.searchByTitle(title);
                break;
            case "2":
                String genre = prompt("  Enter genre: ");
                results = movieService.searchByGenre(genre);
                break;
            case "3":
                String lang = prompt("  Enter language: ");
                results = movieService.searchByLanguage(lang);
                break;
            case "4":
                try {
                    double minRate = Double.parseDouble(prompt("  Enter minimum IMDb rating (e.g. 8.0): "));
                    results = movieService.search(minRate);
                } catch (NumberFormatException e) {
                    System.out.println("  " + red("Invalid rating format."));
                    return;
                }
                break;
            case "5":
                String g = prompt("  Enter genre: ");
                String l = prompt("  Enter language: ");
                results = movieService.search(g, l);
                break;
            default:
                System.out.println("  " + red("Invalid search option."));
                return;
        }

        System.out.println("\n  " + bold("Search Results (" + results.size() + " found):"));
        if (results.isEmpty()) {
            System.out.println("  " + dim("No matching movies found in catalog."));
            return;
        }

        for (int i = 0; i < results.size(); i++) {
            Movie m = results.get(i);
            System.out.printf("  %s %s%-20s%s  Genre: %-10s  Lang: %-8s  Rating: %s%.1f★%s%n",
                    yellow("[" + (i + 1) + "]"),
                    BOLD, m.getTitle(), RESET,
                    m.getGenre(), m.getLanguage(),
                    YELLOW, m.getRating(), RESET);
        }

        String bookPrompt = prompt("\n  Select a movie [1-" + results.size() + "] to view shows & book (or 0 to return): ");
        try {
            int chosenIdx = Integer.parseInt(bookPrompt.trim());
            if (chosenIdx >= 1 && chosenIdx <= results.size()) {
                displayMovieDetailsAndShows(results.get(chosenIdx - 1));
            }
        } catch (NumberFormatException ignored) {}
    }

    // =========================================================================
    // 3. BOOK MOVIE TICKETS
    // =========================================================================
    private void handleBookTickets(String preSelectedShowQuery) {
        Show show;

        if (preSelectedShowQuery != null && !preSelectedShowQuery.trim().isEmpty()) {
            try {
                show = bookingService.getShow(preSelectedShowQuery);
            } catch (ShowNotFoundException e) {
                System.out.println("  " + red("Error: " + e.getMessage()));
                return;
            }
        } else {
            displayAllShowsTable();
            String showInput = prompt("  Enter Show Number [1-N], Show ID (e.g. SHW-101), or Movie Title [0 to cancel]: ");
            if ("0".equals(showInput.trim()) || showInput.isEmpty()) {
                return;
            }

            try {
                show = bookingService.getShow(showInput);
            } catch (ShowNotFoundException e) {
                System.out.println("  " + red("Error: " + e.getMessage()));
                return;
            }
        }

        executeBookingWorkflow(show);
    }

    /**
     * Executes the complete interactive booking workflow with clear typography.
     */
    private void executeBookingWorkflow(Show show) {
        System.out.println();
        System.out.println("  " + bold(cyan("TICKET RESERVATION")));
        System.out.println("  " + dim("-------------------------------------------------"));
        System.out.println("  Movie     : " + bold(show.getMovie().getTitle()) + " (" + show.getMovie().getLanguage() + ")");
        System.out.println("  Multiplex : " + show.getTheatre().getName());
        System.out.println("  Auditorium: " + show.getScreen().getScreenName() + " (" + show.getScreen().getScreenType() + ")");
        System.out.println("  Show Time : " + yellow(show.getShowTime()));
        System.out.println("  Customer  : " + currentCustomer.getName() + " (" + currentCustomer.getPhoneNumber() + ")");
        System.out.println("  " + dim("-------------------------------------------------"));

        // Visual seat matrix
        show.displaySeatLayout();

        System.out.println("  " + bold("Tier Pricing & Inclusions:"));
        System.out.printf("  • VIP (Row A)     : %sRs. %.0f%s  (%s)%n",
                YELLOW, (show.getBasePrice() * SeatType.VIP.getPriceMultiplier()), RESET, SeatType.VIP.getDescription());
        System.out.printf("  • Premium (Row B) : %sRs. %.0f%s  (%s)%n",
                YELLOW, (show.getBasePrice() * SeatType.PREMIUM.getPriceMultiplier()), RESET, SeatType.PREMIUM.getDescription());
        System.out.printf("  • Regular (Row C+): %sRs. %.0f%s  (%s)%n",
                YELLOW, (show.getBasePrice() * SeatType.REGULAR.getPriceMultiplier()), RESET, SeatType.REGULAR.getDescription());

        // Seat selection loop
        List<String> selectedSeatIds = new ArrayList<>();
        double estimatedTotal = 0.0;

        while (true) {
            String seatInput = prompt("\n  Enter Seat IDs separated by commas (e.g. A1, A2 or B3) [or 'cancel']: ");
            if ("cancel".equalsIgnoreCase(seatInput.trim()) || seatInput.trim().isEmpty()) {
                System.out.println("  " + dim("Booking process aborted by user."));
                return;
            }

            String[] rawSeats = seatInput.split(",");
            selectedSeatIds.clear();
            boolean valid = true;

            for (String s : rawSeats) {
                String cleanId = s.trim().toUpperCase();
                if (cleanId.isEmpty()) continue;

                if (!selectedSeatIds.contains(cleanId)) {
                    selectedSeatIds.add(cleanId);
                }

                Seat seatObj = show.getSeat(cleanId);
                if (seatObj == null) {
                    System.out.println("  " + red("Seat '" + cleanId + "' does not exist. Please choose from displayed rows."));
                    valid = false;
                    break;
                } else if (seatObj.isBooked()) {
                    System.out.println("  " + red("Seat '" + cleanId + "' is already booked. Please choose an available seat."));
                    valid = false;
                    break;
                }
            }

            if (!valid || selectedSeatIds.isEmpty()) {
                continue;
            }

            try {
                estimatedTotal = bookingService.calculateTotalAmount(show, selectedSeatIds);
                break;
            } catch (SeatUnavailableException e) {
                System.out.println("  " + red(e.getMessage()));
            }
        }

        // Order Summary
        System.out.println();
        System.out.println("  " + bold(cyan("ORDER SUMMARY")));
        System.out.println("  " + dim("-------------------------------------------------"));
        System.out.println("  Movie    : " + bold(show.getMovie().getTitle()));
        System.out.println("  Auditorium: " + show.getScreen().getScreenName() + " (" + show.getShowTime() + ")");
        System.out.println("  Seats    : " + green(String.join(", ", selectedSeatIds)) + " (" + selectedSeatIds.size() + " seat(s))");
        for (String sId : selectedSeatIds) {
            Seat s = show.getSeat(sId);
            System.out.printf("   - Seat %-3s [%-7s] : Rs. %.2f (%s)%n",
                    s.getSeatId(), s.getSeatType(), s.calculatePrice(show.getBasePrice()), s.getPerks());
        }
        System.out.printf("  Subtotal : %sRs. %.2f%s%n", BOLD + YELLOW, estimatedTotal, RESET);
        System.out.println("  " + dim("-------------------------------------------------"));

        // Promo Code
        String promo = prompt("  Apply Promo Code (Press Enter to skip, or enter 'CINEMA20' for 20% off): ");

        // Payment Gateway
        System.out.println("\n  " + bold("Select Payment Gateway:"));
        System.out.println("  " + yellow("[1]") + " UPI (Google Pay / PhonePe / Paytm) " + dim("[Default: pranshul@oksbi]"));
        System.out.println("  " + yellow("[2]") + " Credit / Debit Card               " + dim("[Default: 4111-2222-3333-4444]"));
        System.out.println("  " + yellow("[3]") + " Net Banking                       " + dim("[Default: HDFC Bank]"));
        String payChoice = prompt("  Choose Payment Mode (1-3) [Press Enter for 1 - UPI]: ");

        Payment payment;
        String pId = "PAY-" + (System.currentTimeMillis() % 1000000);
        double mockAmount = estimatedTotal;

        if (payChoice.trim().isEmpty() || "1".equals(payChoice.trim())) {
            String upiId = prompt("  Enter UPI ID [Press Enter for default: pranshul@oksbi]: ");
            if (upiId.trim().isEmpty()) upiId = "pranshul@oksbi";
            payment = new UPIPayment(pId, mockAmount, upiId);
        } else if ("2".equals(payChoice.trim())) {
            String cardNum = prompt("  Enter Card Number [Press Enter for demo card]: ");
            if (cardNum.trim().isEmpty()) cardNum = "4111222233334444";
            String cardHolder = prompt("  Cardholder Name [Press Enter for " + currentCustomer.getName() + "]: ");
            if (cardHolder.trim().isEmpty()) cardHolder = currentCustomer.getName();
            String expiry = prompt("  Expiry (MM/YY) [Press Enter for 12/28]: ");
            if (expiry.trim().isEmpty()) expiry = "12/28";
            String cvv = prompt("  CVV [Press Enter for 123]: ");
            if (cvv.trim().isEmpty()) cvv = "123";
            payment = new CreditCardPayment(pId, mockAmount, cardNum, cardHolder, expiry, cvv);
        } else if ("3".equals(payChoice.trim())) {
            String bank = prompt("  Bank Name [Press Enter for HDFC Bank]: ");
            if (bank.trim().isEmpty()) bank = "HDFC Bank";
            String accNum = prompt("  Account Number [Press Enter for 987654321]: ");
            if (accNum.trim().isEmpty()) accNum = "987654321";
            payment = new NetBankingPayment(pId, mockAmount, bank, accNum);
        } else {
            System.out.println("  " + red("Invalid payment choice. Booking cancelled."));
            return;
        }

        // Execute Booking
        try {
            System.out.println("\n  " + dim("Authorizing payment with " + payment.getPaymentMethodName() + "..."));
            Booking confirmedBooking = bookingService.createBooking(currentCustomer, show.getShowId(), selectedSeatIds, payment, promo);

            // =========================================================================
            // EXPLICIT CONFIRMATION: MOVIE X IS BOOKED
            // =========================================================================
            String movieTitle = confirmedBooking.getShow().getMovie().getTitle();
            System.out.println();
            System.out.println("  " + bold(green("CONFIRMATION: MOVIE \"" + movieTitle.toUpperCase() + "\" IS BOOKED SUCCESSFULLY")));
            System.out.println("  " + dim("------------------------------------------------------------------"));
            System.out.println("  Customer        : " + bold(currentCustomer.getName()));
            System.out.println("  Movie Title     : " + bold(yellow(movieTitle)) + " (" + confirmedBooking.getShow().getMovie().getLanguage() + ")");
            System.out.println("  Multiplex Venue : " + confirmedBooking.getShow().getTheatre().getName());
            System.out.println("  Auditorium      : " + confirmedBooking.getShow().getScreen().getScreenName());
            System.out.println("  Show Timing     : " + bold(confirmedBooking.getShow().getShowTime()));
            System.out.println("  Confirmed Seats : " + bold(green(confirmedBooking.getSeatSummary())));
            System.out.printf("  Total Paid      : %sRs. %.2f%s via %s%n",
                    BOLD + YELLOW, confirmedBooking.getTotalAmount(), RESET, payment.getPaymentMethodName());
            System.out.println("  Booking Ref     : " + cyan(confirmedBooking.getBookingId()));
            System.out.println("  " + dim("------------------------------------------------------------------"));

            // Ticket receipt
            confirmedBooking.getTicket().displayDetails();
            System.out.println("  " + dim("Ticket slip saved to: data/tickets/" + confirmedBooking.getTicket().getTicketId() + ".txt"));
            System.out.println("  " + dim("Audit logged to: data/bookings.txt"));

        } catch (SeatUnavailableException e) {
            System.out.println("\n  " + red("Booking Failed (Seat Unavailable): " + e.getMessage()));
        } catch (PaymentFailedException e) {
            System.out.println("\n  " + red("Payment Failed: " + e.getMessage()));
        } catch (ShowNotFoundException e) {
            System.out.println("\n  " + red("Show Not Found: " + e.getMessage()));
        } catch (InvalidBookingException e) {
            System.out.println("\n  " + red("Invalid Booking: " + e.getMessage()));
        } catch (Exception e) {
            System.out.println("\n  " + red("Unexpected System Error: " + e.getMessage()));
        }
    }

    // =========================================================================
    // 4. VIEW BOOKINGS & PRINT TICKET
    // =========================================================================
    private void handleViewBookingAndTicket() {
        System.out.println();
        System.out.println("  " + bold(cyan("MY RECORDED BOOKINGS")));
        System.out.println("  " + dim("---------------------------------------------------------------"));
        List<Booking> allBookings = bookingService.getAllBookings();

        if (allBookings.isEmpty()) {
            System.out.println("  " + dim("No booking records found in the system."));
            return;
        }

        for (int i = 0; i < allBookings.size(); i++) {
            Booking b = allBookings.get(i);
            String stColor = b.getStatus() == BookingStatus.CONFIRMED ? BRIGHT_GREEN : BRIGHT_RED;
            System.out.printf("  %s %-9s  Movie: %-16s  Seats: %-8s  Paid: %sRs. %-7.2f%s  [%s%s%s]%n",
                    yellow("[" + (i + 1) + "]"),
                    cyan(b.getBookingId()),
                    bold(b.getShow().getMovie().getTitle()),
                    b.getSeatSummary(),
                    YELLOW, b.getTotalAmount(), RESET,
                    stColor, b.getStatus(), RESET);
        }
        System.out.println("  " + dim("---------------------------------------------------------------"));

        String input = prompt("  Enter Booking Number [1-" + allBookings.size() + "] or Booking ID [0 to return]: ");
        if ("0".equals(input.trim()) || input.isEmpty()) {
            return;
        }

        Booking matched = null;
        try {
            int idx = Integer.parseInt(input.trim());
            if (idx >= 1 && idx <= allBookings.size()) {
                matched = allBookings.get(idx - 1);
            }
        } catch (NumberFormatException ignored) {}

        if (matched == null) {
            matched = bookingService.getBooking(input);
        }

        if (matched == null) {
            System.out.println("  " + red("No booking found matching: " + input));
            return;
        }

        matched.getTicket().displayDetails();
        System.out.println("  " + dim("Payment: " + matched.getPayment().getPaymentReceipt()));
    }

    // =========================================================================
    // 5. CANCEL BOOKING & PROCESS REFUND
    // =========================================================================
    private void handleCancelBooking() {
        System.out.println();
        System.out.println("  " + bold(cyan("CANCEL BOOKING & REFUND")));
        System.out.println("  " + dim("---------------------------------------------------------------"));
        List<Booking> activeBookings = new ArrayList<>();
        for (Booking b : bookingService.getAllBookings()) {
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                activeBookings.add(b);
            }
        }

        if (activeBookings.isEmpty()) {
            System.out.println("  " + dim("No active confirmed bookings eligible for cancellation."));
            return;
        }

        for (int i = 0; i < activeBookings.size(); i++) {
            Booking b = activeBookings.get(i);
            System.out.printf("  %s %-9s  Movie: %-16s  Seats: %-8s  Paid: %sRs. %.2f%s  Time: %s%n",
                    yellow("[" + (i + 1) + "]"),
                    cyan(b.getBookingId()),
                    bold(b.getShow().getMovie().getTitle()),
                    b.getSeatSummary(),
                    YELLOW, b.getTotalAmount(), RESET,
                    b.getShow().getShowTime());
        }
        System.out.println("  " + dim("---------------------------------------------------------------"));

        String input = prompt("  Enter Booking Number [1-" + activeBookings.size() + "] or ID to cancel [0 to abort]: ");
        if ("0".equals(input.trim()) || input.isEmpty()) {
            return;
        }

        Booking toCancel = null;
        try {
            int idx = Integer.parseInt(input.trim());
            if (idx >= 1 && idx <= activeBookings.size()) {
                toCancel = activeBookings.get(idx - 1);
            }
        } catch (NumberFormatException ignored) {}

        if (toCancel == null) {
            toCancel = bookingService.getBooking(input);
        }

        if (toCancel == null) {
            System.out.println("  " + red("Booking not found."));
            return;
        }

        String movieTitle = toCancel.getShow().getMovie().getTitle();
        String confirm = prompt("  Are you sure you want to cancel booking for '" + movieTitle + "'? (Y/N): ");
        if (!"Y".equalsIgnoreCase(confirm.trim())) {
            System.out.println("  " + dim("Cancellation aborted by user."));
            return;
        }

        try {
            double refund = bookingService.cancelBooking(toCancel.getBookingId());
            System.out.println();
            System.out.println("  " + bold(red("MOVIE \"" + movieTitle.toUpperCase() + "\" BOOKING HAS BEEN CANCELLED")));
            System.out.println("  " + dim("------------------------------------------------------------------"));
            System.out.println("  Booking ID       : " + toCancel.getBookingId());
            System.out.println("  Movie Title      : " + movieTitle);
            System.out.println("  Seats Released   : " + green(toCancel.getSeatSummary()) + " (now available for others)");
            System.out.printf("  Refund Processed : %sRs. %.2f%s (90%% refund credited)%n", BOLD + BRIGHT_GREEN, refund, RESET);
            System.out.println("  Storage File     : Synchronized to data/bookings.txt");
            System.out.println("  " + dim("------------------------------------------------------------------"));
        } catch (InvalidBookingException e) {
            System.out.println("  " + red("Cancellation failed: " + e.getMessage()));
        }
    }

    // =========================================================================
    // 6. CUSTOMER PROFILE & LOYALTY
    // =========================================================================
    private void handleCustomerProfile() {
        currentCustomer.displayProfile();
        System.out.printf("  Redeemable Value : %d points = %sRs. %.2f%s discount%n",
                currentCustomer.getLoyaltyPoints(), YELLOW, (currentCustomer.getLoyaltyPoints() * 0.5), RESET);

        System.out.println("\n  " + bold("Options:"));
        System.out.println("  " + yellow("[1]") + " Keep current profile");
        System.out.println("  " + yellow("[2]") + " Update profile info");
        String choice = prompt("  Choice (1/2) [Press Enter to keep]: ");

        if ("2".equals(choice.trim())) {
            String name = prompt("  Enter your Name: ");
            String email = prompt("  Enter your Email: ");
            String phone = prompt("  Enter your 10-digit Phone: ");
            currentCustomer.setName(name);
            currentCustomer.setEmail(email);
            currentCustomer.setPhoneNumber(phone);
            System.out.println("  " + green("Profile updated successfully."));
        }
    }

    // =========================================================================
    // 7. ADMINISTRATOR PORTAL
    // =========================================================================
    private void handleAdminMenu() {
        admin.displayProfile();
        System.out.println("  " + bold("Admin Operations:"));
        System.out.println("  " + yellow("[1]") + " View Revenue & Seat Utilization Report");
        System.out.println("  " + yellow("[2]") + " View All System Bookings (Active & Cancelled)");
        System.out.println("  " + yellow("[3]") + " Add New Movie to Catalog (Persists to disk)");
        System.out.println("  " + yellow("[4]") + " View Raw data/bookings.txt File Content");
        System.out.println("  " + yellow("[0]") + " Back to Main Menu");
        System.out.println("  " + dim("-------------------------------------------------"));
        String choice = prompt("  Select Operation (0-4): ");

        switch (choice.trim()) {
            case "1":
                bookingService.printRevenueReport();
                break;
            case "2":
                List<Booking> list = bookingService.getAllBookings();
                System.out.println("\n  " + bold("All Recorded Bookings (" + list.size() + "):"));
                if (list.isEmpty()) {
                    System.out.println("  " + dim("No bookings recorded yet."));
                } else {
                    for (Booking b : list) {
                        b.displayDetails();
                    }
                }
                break;
            case "3":
                handleAdminAddMovie();
                break;
            case "4":
                List<String> rawLogs = storageService.readRawBookingLogs();
                System.out.println("\n  " + bold("Raw File Content (data/bookings.txt - " + rawLogs.size() + " lines):"));
                for (String line : rawLogs) {
                    System.out.println("  " + dim(line));
                }
                break;
            case "0":
                break;
            default:
                System.out.println("  " + red("Invalid choice."));
        }
    }

    private void handleAdminAddMovie() {
        System.out.println("\n  " + bold(cyan("ADD NEW MOVIE")));
        String id = prompt("  Movie ID (e.g. M107): ");
        String title = prompt("  Title: ");
        String genre = prompt("  Genre: ");
        int duration = 120;
        try {
            duration = Integer.parseInt(prompt("  Duration in minutes (e.g. 135): "));
        } catch (NumberFormatException ignored) {}
        String language = prompt("  Language: ");
        double rating = 8.0;
        try {
            rating = Double.parseDouble(prompt("  Rating (0.0 - 10.0): "));
        } catch (NumberFormatException ignored) {}
        String cert = prompt("  Certification (U, U/A, A): ");

        Movie newMovie = new Movie(id, title, genre, duration, language, rating, cert);
        movieService.addMovie(newMovie);
        System.out.println("  " + green("Movie '" + title + "' added and persisted to data/movies.txt."));
    }

    private String prompt(String message) {
        System.out.print(message);
        if (scanner.hasNextLine()) {
            return scanner.nextLine();
        }
        return "";
    }

    private void pause() {
        System.out.print("\n  " + dim("Press Enter to continue..."));
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }
}
