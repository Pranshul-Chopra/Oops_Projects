package com.movieticket.exception;

/**
 * Thrown when requested movie is not present in the system database.
 */
public class MovieNotFoundException extends MovieBookingException {
    private final String query;

    public MovieNotFoundException(String query) {
        super("No movie matching '" + query + "' was found in the catalog.");
        this.query = query;
    }

    public String getQuery() {
        return query;
    }
}
