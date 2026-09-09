package se.osman.weatherdashboard;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

/** Command-line entry point for the weather dashboard. */
public class DashboardApp {

    private static final int CHART_WIDTH = 30;
    private static final DateTimeFormatter HOUR_FORMAT = DateTimeFormatter.ofPattern("EEE HH:mm", Locale.ENGLISH);

    private final GeocodingClient geocoding;
    private final WeatherClient weather;
    private final Favorites favorites;
    private final PrintStream out;
    private TemperatureUnit unit = TemperatureUnit.CELSIUS;

    public DashboardApp(GeocodingClient geocoding, WeatherClient weather, Favorites favorites, PrintStream out) {
        this.geocoding = geocoding;
        this.weather = weather;
        this.favorites = favorites;
        this.out = out;
    }
}
