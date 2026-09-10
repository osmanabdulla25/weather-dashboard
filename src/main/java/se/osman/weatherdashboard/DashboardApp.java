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

    void printUsage() {
        out.println("Weather Dashboard - commands:");
        out.println("  forecast <city>          show forecast, stats and chart");
        out.println("  compare <city> <city>    compare two cities (use a comma for names with spaces)");
        out.println("  fav add|remove <city>    manage favourite cities");
        out.println("  fav list                 list favourite cities");
        out.println("  unit C|F                 switch temperature unit");
        out.println("  help                     show this help");
        out.println("  quit                     exit");
    }

    private City resolve(String name) throws WeatherException {
        return geocoding.search(name)
                .orElseThrow(() -> new WeatherException("No city found matching '" + name + "'"));
    }

    private String format(OptionalDouble celsius) {
        return celsius.isPresent() ? unit.format(celsius.getAsDouble()) : "n/a";
    }

    private void forecast(String name) throws WeatherException {
        City city = resolve(name);
        Forecast forecast = weather.fetch(city.coordinates());
        List<DailyForecast> days = forecast.daily();

        out.printf("%n%s (%s)%n", city.displayName(), forecast.timezone());
        out.printf("  Min / max:        %s / %s%n",
                format(WeatherStats.minTemperature(days)), format(WeatherStats.maxTemperature(days)));
        out.printf("  Average (hourly): %s%n", format(WeatherStats.averageTemperature(forecast.hourly())));
        out.printf(Locale.ROOT, "  Rainy days:       %d of %d (%.1f mm total)%n",
                WeatherStats.rainyDays(days), days.size(), WeatherStats.totalPrecipitation(days));
        WeatherStats.windiestHour(forecast.hourly()).ifPresent(hour ->
                out.printf(Locale.ROOT, "  Windiest hour:    %s (%.1f km/h)%n",
                        HOUR_FORMAT.format(hour.time()), hour.windSpeed()));
        out.println();
        out.print(new AsciiChart(CHART_WIDTH).render(days, unit));
    }
}
