package com.movieticket.model;

import com.movieticket.interfaces.Displayable;

/**
 * Represents a Movie with title, genre, language, duration, and censor/critic rating.
 * Demonstrates Encapsulation and Constructor Overloading.
 */
public class Movie implements Displayable {
    private String movieId;
    private String title;
    private String genre;
    private int durationMinutes;
    private String language;
    private double rating; // e.g. 8.8/10
    private String certification; // e.g. "U/A", "A", "PG-13"

    // Default Constructor
    public Movie() {
        this("M-000", "Untitled", "General", 120, "English", 7.0, "U/A");
    }

    // Overloaded Constructor with basic info
    public Movie(String movieId, String title, String genre, int durationMinutes, String language) {
        this(movieId, title, genre, durationMinutes, language, 7.5, "U/A");
    }

    // Fully Parameterized Constructor
    public Movie(String movieId, String title, String genre, int durationMinutes, String language, double rating, String certification) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
        this.language = language;
        this.rating = rating;
        this.certification = certification;
    }

    // Encapsulation: Getters and Setters
    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes > 0) {
            this.durationMinutes = durationMinutes;
        }
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating >= 0.0 && rating <= 10.0) {
            this.rating = rating;
        }
    }

    public String getCertification() {
        return certification;
    }

    public void setCertification(String certification) {
        this.certification = certification;
    }

    public String getFormattedDuration() {
        int hrs = durationMinutes / 60;
        int mins = durationMinutes % 60;
        return String.format("%dh %02dm", hrs, mins);
    }

    @Override
    public void displayDetails() {
        String reset = "\u001B[0m";
        String cyan = "\u001B[96m";
        String bold = "\u001B[1m";
        String yellow = "\u001B[93m";

        System.out.printf("  %s[%s]%s %s%-22s%s  Genre: %-10s  Lang: %-7s  %s  Rating: %s%.1f/10%s [%s]%n",
                cyan, movieId, reset,
                bold, title, reset,
                genre, language, getFormattedDuration(),
                yellow, rating, reset, certification);
    }

    @Override
    public String toString() {
        return String.format("%s (%s, %s - %s)", title, language, genre, getFormattedDuration());
    }
}
