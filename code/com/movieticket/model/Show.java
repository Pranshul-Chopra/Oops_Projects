package com.movieticket.model;

import com.movieticket.exception.SeatUnavailableException;
import com.movieticket.interfaces.Bookable;
import com.movieticket.interfaces.Displayable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Show entity representing a scheduled movie screening in a specific screen.
 * Implements Bookable interface to handle seat reservations and visual grid layouts.
 * Demonstrates Collections (LinkedHashMap), Interfaces, and Exception Handling.
 */
public class Show implements Bookable, Displayable {
    private String showId;
    private Movie movie;
    private Theatre theatre;
    private Screen screen;
    private String showTime;
    private double basePrice;
    private Map<String, Seat> seatMap; // SeatId -> Seat instance

    public Show(String showId, Movie movie, Theatre theatre, Screen screen, String showTime, double basePrice) {
        this.showId = showId;
        this.movie = movie;
        this.theatre = theatre;
        this.screen = screen;
        this.showTime = showTime;
        this.basePrice = basePrice;
        this.seatMap = new LinkedHashMap<>();
        initializeSeatsFromScreenTemplate();
    }

    /**
     * Clones the screen template seats to create an independent seat map for this specific show.
     */
    private void initializeSeatsFromScreenTemplate() {
        for (Seat templateSeat : screen.getSeatTemplate()) {
            Seat showSeat;
            char row = templateSeat.getRowName();
            int num = templateSeat.getSeatNumber();
            String id = templateSeat.getSeatId();

            if (templateSeat instanceof VIPSeat) {
                showSeat = new VIPSeat(id, row, num);
            } else if (templateSeat instanceof PremiumSeat) {
                showSeat = new PremiumSeat(id, row, num);
            } else {
                showSeat = new RegularSeat(id, row, num);
            }
            seatMap.put(id.toUpperCase(), showSeat);
        }
    }

    @Override
    public synchronized boolean reserveSeat(String seatId) throws SeatUnavailableException {
        if (seatId == null) {
            throw new SeatUnavailableException("null", "Seat ID cannot be null.");
        }
        String key = seatId.trim().toUpperCase();
        if (!seatMap.containsKey(key)) {
            throw new SeatUnavailableException(key, "Seat '" + key + "' does not exist in " + screen.getScreenName());
        }

        Seat seat = seatMap.get(key);
        if (seat.isBooked()) {
            throw new SeatUnavailableException(key, "Seat '" + key + "' is already booked!");
        }

        seat.setBooked(true);
        return true;
    }

    @Override
    public synchronized boolean releaseSeat(String seatId) {
        if (seatId == null) return false;
        String key = seatId.trim().toUpperCase();
        if (seatMap.containsKey(key)) {
            Seat seat = seatMap.get(key);
            if (seat.isBooked()) {
                seat.setBooked(false);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isAvailable(String seatId) {
        if (seatId == null) return false;
        String key = seatId.trim().toUpperCase();
        Seat seat = seatMap.get(key);
        return seat != null && !seat.isBooked();
    }

    @Override
    public void displaySeatLayout() {
        String reset = "\u001B[0m";
        String cyan = "\u001B[96m";
        String bold = "\u001B[1m";
        String green = "\u001B[92m";
        String red = "\u001B[91m";
        String magenta = "\u001B[95m";
        String yellow = "\u001B[93m";

        System.out.println("\n" + cyan + "  [ ======================== SCREEN THIS WAY ======================== ]" + reset + "\n");

        char currentRow = ' ';
        for (Seat seat : seatMap.values()) {
            if (seat.getRowName() != currentRow) {
                if (currentRow != ' ') {
                    System.out.println();
                }
                currentRow = seat.getRowName();
                String tierLabel;
                if (seat instanceof VIPSeat) {
                    tierLabel = magenta + bold + "VIP     (Rs." + (int)seat.calculatePrice(basePrice) + ")" + reset;
                } else if (seat instanceof PremiumSeat) {
                    tierLabel = cyan + bold + "PREMIUM (Rs." + (int)seat.calculatePrice(basePrice) + ")" + reset;
                } else {
                    tierLabel = yellow + bold + "REGULAR (Rs." + (int)seat.calculatePrice(basePrice) + ")" + reset;
                }
                System.out.printf("  %-30s : ", tierLabel);
            }

            String statusSymbol;
            if (seat.isBooked()) {
                statusSymbol = red + bold + "[ X ]" + reset;
            } else {
                statusSymbol = green + bold + "[" + seat.getSeatId() + "]" + reset;
            }
            System.out.print(statusSymbol + " ");
        }
        System.out.println("\n");
        System.out.println("  Legend: " + green + bold + "[SeatID]" + reset + " Available   "
                + red + bold + "[ X ]" + reset + " Booked   "
                + bold + "Available: " + green + getAvailableSeatCount() + reset + " / " + seatMap.size());
        System.out.println();
    }

    public int getAvailableSeatCount() {
        int count = 0;
        for (Seat s : seatMap.values()) {
            if (!s.isBooked()) count++;
        }
        return count;
    }

    public Seat getSeat(String seatId) {
        if (seatId == null) return null;
        return seatMap.get(seatId.trim().toUpperCase());
    }

    public Map<String, Seat> getSeatMap() {
        return seatMap;
    }

    public String getShowId() {
        return showId;
    }

    public Movie getMovie() {
        return movie;
    }

    public Theatre getTheatre() {
        return theatre;
    }

    public Screen getScreen() {
        return screen;
    }

    public String getShowTime() {
        return showTime;
    }

    public double getBasePrice() {
        return basePrice;
    }

    @Override
    public void displayDetails() {
        String reset = "\u001B[0m";
        String cyan = "\u001B[96m";
        String bold = "\u001B[1m";
        String green = "\u001B[92m";
        String yellow = "\u001B[93m";

        System.out.printf("  %s[%s]%s %s%-20s%s  Time: %s%-8s%s  Screen: %-10s  Base: %sRs.%.0f%s  Open: %s%d/%d%s%n",
                cyan, showId, reset,
                bold, movie.getTitle(), reset,
                yellow, showTime, reset,
                screen.getScreenName(),
                yellow, basePrice, reset,
                green, getAvailableSeatCount(), seatMap.size(), reset);
    }

    @Override
    public String toString() {
        return String.format("%s - %s at %s (%s, %s)",
                showId, movie.getTitle(), showTime, screen.getScreenName(), theatre.getName());
    }
}
