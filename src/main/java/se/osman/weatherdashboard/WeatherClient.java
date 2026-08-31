package se.osman.weatherdashboard;

import java.util.Locale;
import java.util.Objects;

/** Fetches forecasts from the Open-Meteo forecast API. */
public class WeatherClient {

    private static final String BASE_URL = "https://api.open-meteo.com/v1/forecast";
    private static final String HOURLY = "temperature_2m,precipitation,wind_speed_10m";
    private static final String DAILY = "temperature_2m_max,temperature_2m_min,precipitation_sum";

    private final Fetcher fetcher;

    public WeatherClient(Fetcher fetcher) {
        this.fetcher = Objects.requireNonNull(fetcher);
    }

    static String buildUrl(Coordinates coordinates) {
        // Locale.ROOT so we always get a decimal point, even on Swedish systems
        return String.format(Locale.ROOT, "%s?latitude=%.4f&longitude=%.4f&hourly=%s&daily=%s&timezone=auto",
                BASE_URL, coordinates.latitude(), coordinates.longitude(), HOURLY, DAILY);
    }

    /**
     * Fetches the forecast for the given position.
     *
     * @throws WeatherException if the request fails or the response cannot be parsed
     */
    public Forecast fetch(Coordinates coordinates) throws WeatherException {
        String body = fetcher.get(buildUrl(coordinates));
        try {
            return ForecastMapper.fromJson(body);
        } catch (RuntimeException e) {
            throw new WeatherException("Could not understand the forecast response: " + e.getMessage(), e);
        }
    }
}
