package se.osman.weatherdashboard;

/** Signals that weather data could not be retrieved, e.g. because of a network failure. */
public class WeatherException extends Exception {

    public WeatherException(String message) {
        super(message);
    }

    public WeatherException(String message, Throwable cause) {
        super(message, cause);
    }
}
