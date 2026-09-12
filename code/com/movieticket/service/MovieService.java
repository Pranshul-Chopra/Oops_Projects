package com.movieticket.service;

import com.movieticket.exception.MovieNotFoundException;
import com.movieticket.interfaces.Searchable;
import com.movieticket.model.Movie;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service managing movie catalog and search queries.
 * Demonstrates Method Overloading (Compile-Time Polymorphism), Collections, and Streams.
 */
public class MovieService implements Searchable {
    private final List<Movie> movies;
    private final StorageService storageService;

    public MovieService(StorageService storageService) {
        this.storageService = storageService;
        this.movies = new ArrayList<>(storageService.loadMovies());
    }

    public synchronized void addMovie(Movie movie) {
        if (movie != null) {
            movies.add(movie);
            storageService.appendMovie(movie);
        }
    }

    public List<Movie> getAllMovies() {
        return Collections.unmodifiableList(movies);
    }

    public Movie getMovieById(String movieId) throws MovieNotFoundException {
        for (Movie m : movies) {
            if (m.getMovieId().equalsIgnoreCase(movieId)) {
                return m;
            }
        }
        throw new MovieNotFoundException(movieId);
    }

    // --- Searchable Interface Implementation ---

    @Override
    public List<Movie> searchByTitle(String title) {
        if (title == null || title.trim().isEmpty()) return Collections.emptyList();
        String query = title.trim().toLowerCase();
        return movies.stream()
                .filter(m -> m.getTitle().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    @Override
    public List<Movie> searchByGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) return Collections.emptyList();
        String query = genre.trim().toLowerCase();
        return movies.stream()
                .filter(m -> m.getGenre().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    @Override
    public List<Movie> searchByLanguage(String language) {
        if (language == null || language.trim().isEmpty()) return Collections.emptyList();
        String query = language.trim().toLowerCase();
        return movies.stream()
                .filter(m -> m.getLanguage().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    // --- Method Overloading (Compile-time Polymorphism) ---

    /**
     * Overload 1: Generic single keyword search matching title, genre, or language.
     */
    public List<Movie> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return Collections.emptyList();
        String query = keyword.trim().toLowerCase();
        return movies.stream()
                .filter(m -> m.getTitle().toLowerCase().contains(query)
                        || m.getGenre().toLowerCase().contains(query)
                        || m.getLanguage().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    /**
     * Overload 2: Combined genre and language search filter.
     */
    public List<Movie> search(String genre, String language) {
        String gQuery = (genre != null) ? genre.trim().toLowerCase() : "";
        String lQuery = (language != null) ? language.trim().toLowerCase() : "";

        return movies.stream()
                .filter(m -> (gQuery.isEmpty() || m.getGenre().toLowerCase().contains(gQuery))
                        && (lQuery.isEmpty() || m.getLanguage().toLowerCase().contains(lQuery)))
                .collect(Collectors.toList());
    }

    /**
     * Overload 3: Rating threshold filter.
     */
    public List<Movie> search(double minRating) {
        return movies.stream()
                .filter(m -> m.getRating() >= minRating)
                .collect(Collectors.toList());
    }
}
