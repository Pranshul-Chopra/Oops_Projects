package com.movieticket.exception;

/**
 * Thrown when requested show identifier is not found in the theatre catalog.
 */
public class ShowNotFoundException extends MovieBookingException {
    private final String showId;

    public ShowNotFoundException(String showId) {
        super("Show with ID '" + showId + "' was not found.");
        this.showId = showId;
    }

    public String getShowId() {
        return showId;
    }
}
