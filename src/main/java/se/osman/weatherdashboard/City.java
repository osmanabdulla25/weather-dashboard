package se.osman.weatherdashboard;

import java.util.Objects;

/**
 * A city returned by the geocoding API.
 *
 * @param name        city name as reported by the API
 * @param country     country name, may be empty
 * @param coordinates position of the city
 */
public record City(String name, String country, Coordinates coordinates) {

    public City {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(coordinates, "coordinates");
        country = country == null ? "" : country;
    }

    /** Returns e.g. {@code "Stockholm, Sweden"}, or just the name if the country is unknown. */
    public String displayName() {
        return country.isEmpty() ? name : name + ", " + country;
    }
}
