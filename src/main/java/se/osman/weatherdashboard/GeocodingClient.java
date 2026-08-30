package se.osman.weatherdashboard;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Resolves city names to coordinates using the Open-Meteo geocoding API. */
public class GeocodingClient {

    private static final String BASE_URL = "https://geocoding-api.open-meteo.com/v1/search";

    private final Fetcher fetcher;

    public GeocodingClient(Fetcher fetcher) {
        this.fetcher = Objects.requireNonNull(fetcher);
    }

    static String buildUrl(String name) {
        return BASE_URL + "?name=" + URLEncoder.encode(name.strip(), StandardCharsets.UTF_8) + "&count=1";
    }

    /**
     * Looks up the best match for a city name.
     *
     * @return the city, or empty if nothing matched
     * @throws WeatherException if the request fails or the response is malformed
     */
    public Optional<City> search(String name) throws WeatherException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("City name must not be empty");
        }
        String body = fetcher.get(buildUrl(name));
        try {
            Map<String, Object> root = ForecastMapper.object(JsonParser.parse(body), "root");
            if (!(root.get("results") instanceof List<?> results) || results.isEmpty()) {
                return Optional.empty();
            }
            Map<String, Object> first = ForecastMapper.object(results.get(0), "result");
            String cityName = (String) first.get("name");
            String country = first.get("country") instanceof String c ? c : "";
            double latitude = ((Number) first.get("latitude")).doubleValue();
            double longitude = ((Number) first.get("longitude")).doubleValue();
            return Optional.of(new City(cityName, country, new Coordinates(latitude, longitude)));
        } catch (RuntimeException e) {
            throw new WeatherException("Could not understand the geocoding response", e);
        }
    }
}
