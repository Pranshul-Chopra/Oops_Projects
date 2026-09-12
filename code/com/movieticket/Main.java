package com.movieticket;

import com.movieticket.service.BookingService;
import com.movieticket.service.MovieService;
import com.movieticket.service.StorageService;
import com.movieticket.ui.MenuController;

/**
 * Main application entry point for the Movie Ticket Booking System.
 * Initializes storage, services, and launches the menu-driven UI.
 */
public class Main {
    public static void main(String[] args) {
        // Initialize file storage service (creates data directory and seeds sample movies if absent)
        StorageService storageService = new StorageService();
        storageService.seedDefaultMoviesIfAbsent();

        // Initialize business domain services
        MovieService movieService = new MovieService(storageService);
        BookingService bookingService = new BookingService(storageService, movieService);

        // Launch Console User Interface
        MenuController menuController = new MenuController(movieService, bookingService, storageService);
        menuController.start();
    }
}
