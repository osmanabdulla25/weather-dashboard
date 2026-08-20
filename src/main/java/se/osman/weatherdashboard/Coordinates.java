package se.osman.weatherdashboard;

/**
 * A geographic position in decimal degrees.
 *
 * @param latitude  between -90 and 90
 * @param longitude between -180 and 180
 */
public record Coordinates(double latitude, double longitude) {

    public Coordinates {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude out of range: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude out of range: " + longitude);
        }
    }
}
