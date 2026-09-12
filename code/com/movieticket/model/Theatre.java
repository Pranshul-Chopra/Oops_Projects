package com.movieticket.model;

import com.movieticket.interfaces.Displayable;
import java.util.ArrayList;
import java.util.List;

/**
 * Theatre entity representing a multiplex or cinema hall.
 * Demonstrates Aggregation of Screens and Collections.
 */
public class Theatre implements Displayable {
    private String theatreId;
    private String name;
    private String city;
    private String location;
    private List<Screen> screens;

    public Theatre() {
        this("T-101", "PVR INOX Premiere", "New Delhi", "Connaught Place, Central Delhi");
    }

    public Theatre(String theatreId, String name, String city, String location) {
        this.theatreId = theatreId;
        this.name = name;
        this.city = city;
        this.location = location;
        this.screens = new ArrayList<>();
    }

    public void addScreen(Screen screen) {
        if (screen != null) {
            screens.add(screen);
        }
    }

    public Screen getScreen(String screenId) {
        for (Screen s : screens) {
            if (s.getScreenId().equalsIgnoreCase(screenId)) {
                return s;
            }
        }
        return null;
    }

    public String getTheatreId() {
        return theatreId;
    }

    public void setTheatreId(String theatreId) {
        this.theatreId = theatreId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<Screen> getScreens() {
        return screens;
    }

    @Override
    public void displayDetails() {
        System.out.printf("[%s] %-24s | %s, %s | Screens: %d%n",
                theatreId, name, location, city, screens.size());
    }

    @Override
    public String toString() {
        return String.format("%s, %s (%s)", name, location, city);
    }
}
