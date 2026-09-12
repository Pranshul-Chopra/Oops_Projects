package com.movieticket.service;

import com.movieticket.model.Booking;
import com.movieticket.model.Movie;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Service responsible for persistent file storage of movies, shows, and bookings.
 * Demonstrates Java File I/O, Exception Handling (try-with-resources), and Persistence.
 */
public class StorageService {
    private static final String DATA_DIR = "data";
    private static final String MOVIES_FILE = DATA_DIR + File.separator + "movies.txt";
    private static final String BOOKINGS_FILE = DATA_DIR + File.separator + "bookings.txt";

    public StorageService() {
        ensureDataDirectoryExists();
    }

    private void ensureDataDirectoryExists() {
        try {
            File dir = new File(DATA_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
        } catch (Exception e) {
            System.err.println("Failed to create data directory: " + e.getMessage());
        }
    }

    /**
     * Initializes default movies file if it doesn't exist.
     */
    public void seedDefaultMoviesIfAbsent() {
        File file = new File(MOVIES_FILE);
        if (!file.exists()) {
            List<String> defaultLines = List.of(
                "M101|Inception|Sci-Fi|148|English|8.8|U/A",
                "M102|Interstellar|Sci-Fi|169|English|8.7|U/A",
                "M103|The Dark Knight|Action|152|English|9.0|A",
                "M104|Dangal|Drama|161|Hindi|8.3|U/A",
                "M105|RRR|Action|187|Telugu|7.8|U/A",
                "M106|Spirited Away|Animation|125|Japanese|8.6|U"
            );
            saveLinesToFile(MOVIES_FILE, defaultLines, false);
        }
    }

    /**
     * Loads movie catalog from persistent file.
     */
    public List<Movie> loadMovies() {
        List<Movie> movies = new ArrayList<>();
        File file = new File(MOVIES_FILE);
        if (!file.exists()) {
            seedDefaultMoviesIfAbsent();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(MOVIES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    String id = parts[0];
                    String title = parts[1];
                    String genre = parts[2];
                    int duration = Integer.parseInt(parts[3]);
                    String lang = parts[4];
                    double rating = Double.parseDouble(parts[5]);
                    String cert = parts[6];

                    movies.add(new Movie(id, title, genre, duration, lang, rating, cert));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error reading movie data file: " + e.getMessage());
        }
        return movies;
    }

    /**
     * Saves or appends a new movie record to movies.txt.
     */
    public synchronized void appendMovie(Movie movie) {
        String line = String.format("%s|%s|%s|%d|%s|%.1f|%s",
                movie.getMovieId(), movie.getTitle(), movie.getGenre(),
                movie.getDurationMinutes(), movie.getLanguage(),
                movie.getRating(), movie.getCertification());
        saveLinesToFile(MOVIES_FILE, List.of(line), true);
    }

    /**
     * Appends a confirmed booking record to bookings.txt.
     */
    public synchronized void appendBookingRecord(Booking booking) {
        String record = String.format("%s|%s|%s|%s|%s|%.2f|%s|%s",
                booking.getBookingId(),
                booking.getCustomer().getName(),
                booking.getShow().getShowId(),
                booking.getShow().getMovie().getTitle(),
                booking.getSeatSummary(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookingTime());

        saveLinesToFile(BOOKINGS_FILE, List.of(record), true);
    }

    /**
     * Rewrites bookings.txt when a booking status changes (e.g., cancellation).
     */
    public synchronized void rewriteAllBookings(List<Booking> bookings) {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) {
            lines.add(String.format("%s|%s|%s|%s|%s|%.2f|%s|%s",
                    b.getBookingId(),
                    b.getCustomer().getName(),
                    b.getShow().getShowId(),
                    b.getShow().getMovie().getTitle(),
                    b.getSeatSummary(),
                    b.getTotalAmount(),
                    b.getStatus(),
                    b.getBookingTime()));
        }
        saveLinesToFile(BOOKINGS_FILE, lines, false);
    }

    /**
     * Reads all raw booking records from bookings.txt for audit/reporting.
     */
    public List<String> readRawBookingLogs() {
        List<String> logs = new ArrayList<>();
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            return logs;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    logs.add(line.trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading booking logs: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Parses all raw booking records from bookings.txt into string token arrays.
     */
    public List<String[]> loadRawBookingRecords() {
        List<String[]> records = new ArrayList<>();
        List<String> lines = readRawBookingLogs();
        for (String line : lines) {
            String[] parts = line.split("\\|");
            if (parts.length >= 8) {
                records.add(parts);
            }
        }
        return records;
    }

    /**
     * Saves a printable ticket receipt to a separate text file on disk.
     */
    public void saveTicketToFile(Booking booking) {
        String ticketDir = DATA_DIR + File.separator + "tickets";
        new File(ticketDir).mkdirs();
        String filename = ticketDir + File.separator + booking.getTicket().getTicketId() + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write(booking.getTicket().getFormattedTicket());
            writer.write("\nPayment Reference: " + booking.getPayment().getTransactionReference() + "\n");
            writer.write("Payment Mode: " + booking.getPayment().getPaymentMethodName() + "\n");
        } catch (IOException e) {
            System.err.println("Failed to write physical ticket receipt: " + e.getMessage());
        }
    }

    private synchronized void saveLinesToFile(String filePath, List<String> lines, boolean append) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, append))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("File write error on " + filePath + ": " + e.getMessage());
        }
    }
}
