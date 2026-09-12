package com.movieticket.model;

import com.movieticket.interfaces.Displayable;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen entity representing an auditorium inside a theatre.
 * Demonstrates Composition and Collection usage.
 */
public class Screen implements Displayable {
    private String screenId;
    private String screenName;
    private String screenType; // "IMAX 3D", "4DX", "Dolby Atmos 2D"
    private int totalRows;
    private int seatsPerRow;
    private List<Seat> seatTemplate;

    public Screen() {
        this("SCR-1", "Audi 1", "Dolby Atmos 2D", 4, 6);
    }

    public Screen(String screenId, String screenName, String screenType, int totalRows, int seatsPerRow) {
        this.screenId = screenId;
        this.screenName = screenName;
        this.screenType = screenType;
        this.totalRows = totalRows;
        this.seatsPerRow = seatsPerRow;
        this.seatTemplate = new ArrayList<>();
        initializeSeatTemplate();
    }

    /**
     * Initializes default seat layout with VIP, Premium, and Regular tiers.
     */
    private void initializeSeatTemplate() {
        for (int r = 0; r < totalRows; r++) {
            char rowChar = (char) ('A' + r);
            for (int s = 1; s <= seatsPerRow; s++) {
                String seatId = "" + rowChar + s;
                if (r == 0) {
                    // Row A is VIP
                    seatTemplate.add(new VIPSeat(seatId, rowChar, s));
                } else if (r == 1) {
                    // Row B is Premium
                    seatTemplate.add(new PremiumSeat(seatId, rowChar, s));
                } else {
                    // Rows C, D... are Regular
                    seatTemplate.add(new RegularSeat(seatId, rowChar, s));
                }
            }
        }
    }

    public String getScreenId() {
        return screenId;
    }

    public void setScreenId(String screenId) {
        this.screenId = screenId;
    }

    public String getScreenName() {
        return screenName;
    }

    public void setScreenName(String screenName) {
        this.screenName = screenName;
    }

    public String getScreenType() {
        return screenType;
    }

    public void setScreenType(String screenType) {
        this.screenType = screenType;
    }

    public int getTotalCapacity() {
        return totalRows * seatsPerRow;
    }

    public List<Seat> getSeatTemplate() {
        return seatTemplate;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    @Override
    public void displayDetails() {
        System.out.printf("[%s] %-12s | Type: %-15s | Capacity: %d seats (%d rows x %d seats)%n",
                screenId, screenName, screenType, getTotalCapacity(), totalRows, seatsPerRow);
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", screenName, screenType);
    }
}
