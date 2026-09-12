package com.movieticket.interfaces;

import com.movieticket.model.Movie;
import java.util.List;

/**
 * Interface defining search capabilities across the movie database.
 */
public interface Searchable {
    List<Movie> searchByTitle(String title);
    List<Movie> searchByGenre(String genre);
    List<Movie> searchByLanguage(String language);
}
