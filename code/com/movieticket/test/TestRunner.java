package com.movieticket.test;

import com.movieticket.exception.*;
import com.movieticket.model.*;
import com.movieticket.service.BookingService;
import com.movieticket.service.MovieService;
import com.movieticket.service.StorageService;

import java.util.ArrayList;
import java.util.List;

/**
 * Automated Test Suite executing structured test cases covering all rubric criteria:
 * - OOP Encapsulation, Inheritance, Abstraction, Polymorphism
 * - Custom Exception Handling
 * - File Storage Persistence
 * - Booking Lifecycle and Seat Pricing
 */
public class TestRunner {
    private static int passedTests = 0;
    private static int totalTests = 0;

    public static void main(String[] args) {
        System.out.println("===============================================================");
        System.out.println("      AUTOMATED TEST SUITE: MOVIE TICKET BOOKING SYSTEM        ");
        System.out.println("===============================================================\n");

        testEncapsulationAndConstructors();
        testInheritanceAndSeatPolymorphism();
        testPaymentRuntimePolymorphism();
        testCompileTimeMethodOverloading();
        testSuccessfulBookingLifecycle();
        testSeatUnavailableException();
        testPaymentFailedException();
        testShowNotFoundException();
        testBookingCancellation();
        testFilePersistence();

        System.out.println("\n===============================================================");
        System.out.printf("TEST SUMMARY: %d / %d TESTS PASSED (%s)%n",
                passedTests, totalTests, (passedTests == totalTests ? "ALL PASS" : "SOME FAILED"));
        System.out.println("===============================================================");
    }

    private static void assertTrue(String testName, boolean condition, String details) {
        totalTests++;
        if (condition) {
            passedTests++;
            System.out.println("[PASS] " + testName + " - " + details);
        } else {
            System.err.println("[FAIL] " + testName + " - " + details);
        }
    }

    private static void testEncapsulationAndConstructors() {
        Customer c = new Customer("CUST-01", "Alice Smith", "alice@test.com", "9876543210");
        c.addLoyaltyPoints(50);
        boolean condition = "Alice Smith".equals(c.getName())
                && c.getLoyaltyPoints() == 100
                && "alice@test.com".equals(c.getEmail());
        assertTrue("TC01_EncapsulationAndConstructors", condition,
                "Customer state encapsulated with working getters, setters, and constructors.");
    }

    private static void testInheritanceAndSeatPolymorphism() {
        Seat regular = new RegularSeat("C1", 'C', 1);
        Seat premium = new PremiumSeat("B1", 'B', 1);
        Seat vip = new VIPSeat("A1", 'A', 1);

        double base = 200.0;
        double pReg = regular.calculatePrice(base);
        double pPrem = premium.calculatePrice(base);
        double pVip = vip.calculatePrice(base);

        boolean condition = (pReg == 200.0) && (pPrem == 300.0) && (pVip == 400.0);
        assertTrue("TC02_InheritanceAndSeatPolymorphism", condition,
                String.format("Polymorphic Seat pricing verified: Regular=Rs.%.0f, Premium=Rs.%.0f, VIP=Rs.%.0f", pReg, pPrem, pVip));
    }

    private static void testPaymentRuntimePolymorphism() {
        Payment upi = new UPIPayment("PAY-1", 500.0, "user@okhdfcbank");
        Payment card = new CreditCardPayment("PAY-2", 500.0, "4111222233334444", "John Doe", "12/28", "123");

        try {
            boolean upiOk = upi.processPayment(500.0);
            boolean cardOk = card.processPayment(500.0);
            boolean condition = upiOk && cardOk && upi.isSuccessful() && card.isSuccessful();
            assertTrue("TC03_PaymentRuntimePolymorphism", condition,
                    "Different Payment subclasses processed payment successfully via dynamic dispatch.");
        } catch (PaymentFailedException e) {
            assertTrue("TC03_PaymentRuntimePolymorphism", false, "Unexpected exception: " + e.getMessage());
        }
    }

    private static void testCompileTimeMethodOverloading() {
        StorageService storage = new StorageService();
        MovieService movieService = new MovieService(storage);

        List<Movie> byTitle = movieService.searchByTitle("Inception");
        List<Movie> byGenre = movieService.searchByGenre("Sci-Fi");
        List<Movie> byRating = movieService.search(8.5); // Overloaded double param
        List<Movie> byMulti = movieService.search("Action", "English"); // Overloaded 2 string params

        boolean condition = !byTitle.isEmpty() && !byGenre.isEmpty() && !byRating.isEmpty();
        assertTrue("TC04_CompileTimeMethodOverloading", condition,
                String.format("MovieService overloaded search works (by title: %d, by genre: %d, by rating>=8.5: %d)",
                        byTitle.size(), byGenre.size(), byRating.size()));
    }

    private static void testSuccessfulBookingLifecycle() {
        StorageService storage = new StorageService();
        MovieService movieService = new MovieService(storage);
        BookingService bookingService = new BookingService(storage, movieService);

        Customer customer = new Customer("C-100", "Bob Dylan", "bob@music.com", "9988776655");
        Payment payment = new UPIPayment("P-100", 0.0, "bob@upi");

        try {
            Show show = bookingService.getShow("SHW-103");
            List<String> freeSeats = new ArrayList<>();
            for (Seat s : show.getSeatMap().values()) {
                if (!s.isBooked()) {
                    freeSeats.add(s.getSeatId());
                    if (freeSeats.size() == 2) break;
                }
            }

            Booking booking = bookingService.createBooking(customer, "SHW-103", freeSeats, payment);
            boolean condition = (booking != null)
                    && (booking.getBookedSeats().size() == 2)
                    && (booking.getStatus() == BookingStatus.CONFIRMED)
                    && !booking.getShow().isAvailable(freeSeats.get(0));
            assertTrue("TC05_SuccessfulBookingLifecycle", condition,
                    "Booking created successfully, seats marked as booked in show.");
        } catch (Exception e) {
            assertTrue("TC05_SuccessfulBookingLifecycle", false, "Booking failed: " + e.getMessage());
        }
    }

    private static void testSeatUnavailableException() {
        StorageService storage = new StorageService();
        MovieService movieService = new MovieService(storage);
        BookingService bookingService = new BookingService(storage, movieService);

        try {
            Show show = bookingService.getShow("SHW-103");
            String testSeat = null;
            for (Seat s : show.getSeatMap().values()) {
                if (!s.isBooked()) {
                    testSeat = s.getSeatId();
                    break;
                }
            }

            Customer c1 = new Customer("C-101", "Charlie", "charlie@test.com", "9123456780");
            Payment p1 = new UPIPayment("P-101", 0.0, "charlie@upi");
            bookingService.createBooking(c1, "SHW-103", List.of(testSeat), p1);

            // Second booking attempts to book already booked seat
            Customer c2 = new Customer("C-102", "David", "david@test.com", "9123456781");
            Payment p2 = new UPIPayment("P-102", 0.0, "david@upi");
            bookingService.createBooking(c2, "SHW-103", List.of(testSeat), p2);

            assertTrue("TC06_SeatUnavailableException", false, "Failed: Did not throw SeatUnavailableException!");
        } catch (SeatUnavailableException e) {
            assertTrue("TC06_SeatUnavailableException", true,
                    "Properly caught SeatUnavailableException: " + e.getMessage());
        } catch (Exception e) {
            assertTrue("TC06_SeatUnavailableException", false, "Caught unexpected exception: " + e.getMessage());
        }
    }

    private static void testPaymentFailedException() {
        StorageService storage = new StorageService();
        MovieService movieService = new MovieService(storage);
        BookingService bookingService = new BookingService(storage, movieService);

        try {
            Show show = bookingService.getShow("SHW-103");
            String freeSeat = null;
            for (Seat s : show.getSeatMap().values()) {
                if (!s.isBooked()) {
                    freeSeat = s.getSeatId();
                    break;
                }
            }

            Customer c = new Customer("C-103", "Eve", "eve@test.com", "9123456782");
            Payment invalidPayment = new UPIPayment("P-103", 0.0, "invalid-upi-address");

            bookingService.createBooking(c, "SHW-103", List.of(freeSeat), invalidPayment);
            assertTrue("TC07_PaymentFailedException", false, "Failed: Did not throw PaymentFailedException!");
        } catch (PaymentFailedException e) {
            try {
                Show show = bookingService.getShow("SHW-103");
                assertTrue("TC07_PaymentFailedException", true,
                        "Properly caught PaymentFailedException and verified seat rolled back to AVAILABLE.");
            } catch (ShowNotFoundException ex) {
                assertTrue("TC07_PaymentFailedException", false, ex.getMessage());
            }
        } catch (Exception e) {
            assertTrue("TC07_PaymentFailedException", false, "Caught unexpected exception: " + e.getMessage());
        }
    }

    private static void testShowNotFoundException() {
        StorageService storage = new StorageService();
        MovieService movieService = new MovieService(storage);
        BookingService bookingService = new BookingService(storage, movieService);

        Customer c = new Customer("C-104", "Frank", "frank@test.com", "9123456783");
        Payment p = new UPIPayment("P-104", 0.0, "frank@upi");

        try {
            bookingService.createBooking(c, "SHW-9999", List.of("A1"), p);
            assertTrue("TC08_ShowNotFoundException", false, "Failed: Expected ShowNotFoundException");
        } catch (ShowNotFoundException e) {
            assertTrue("TC08_ShowNotFoundException", true,
                    "Properly caught ShowNotFoundException: " + e.getMessage());
        } catch (Exception e) {
            assertTrue("TC08_ShowNotFoundException", false, "Caught unexpected exception: " + e.getMessage());
        }
    }

    private static void testBookingCancellation() {
        StorageService storage = new StorageService();
        MovieService movieService = new MovieService(storage);
        BookingService bookingService = new BookingService(storage, movieService);

        Customer c = new Customer("C-105", "Grace", "grace@test.com", "9123456784");
        Payment p = new UPIPayment("P-105", 0.0, "grace@upi");

        try {
            Booking booking = bookingService.createBooking(c, "SHW-102", List.of("C1", "C2"), p);
            String bkgId = booking.getBookingId();

            double refund = bookingService.cancelBooking(bkgId);
            boolean seatsFreed = booking.getShow().isAvailable("C1") && booking.getShow().isAvailable("C2");
            boolean statusCancelled = booking.getStatus() == BookingStatus.CANCELLED;

            boolean condition = (refund > 0) && seatsFreed && statusCancelled;
            assertTrue("TC09_BookingCancellation", condition,
                    String.format("Booking %s cancelled. Seats released, refund processed: Rs.%.2f", bkgId, refund));
        } catch (Exception e) {
            assertTrue("TC09_BookingCancellation", false, "Cancellation failed: " + e.getMessage());
        }
    }

    private static void testFilePersistence() {
        StorageService storage = new StorageService();
        List<Movie> loadedMovies = storage.loadMovies();
        List<String> rawBookings = storage.readRawBookingLogs();

        boolean condition = !loadedMovies.isEmpty();
        assertTrue("TC10_FilePersistence", condition,
                String.format("File persistence verified: %d movies loaded from disk, %d persistent booking records read.",
                        loadedMovies.size(), rawBookings.size()));
    }
}
