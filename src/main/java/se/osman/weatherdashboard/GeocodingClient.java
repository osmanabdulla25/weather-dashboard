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
}
