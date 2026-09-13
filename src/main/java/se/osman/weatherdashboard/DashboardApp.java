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

    private void compare(String arguments) throws WeatherException {
        String[] names = arguments.contains(",") ? arguments.split("\\s*,\\s*") : arguments.split("\\s+");
        if (names.length != 2 || names[0].isBlank() || names[1].isBlank()) {
            throw new IllegalArgumentException("Usage: compare <city> <city>");
        }
        City first = resolve(names[0]);
        City second = resolve(names[1]);
        Forecast a = weather.fetch(first.coordinates());
        Forecast b = weather.fetch(second.coordinates());

        String row = "%-18s %12s %12s%n";
        out.printf("%n" + row, "", first.name(), second.name());
        out.printf(row, "Min temperature", format(WeatherStats.minTemperature(a.daily())),
                format(WeatherStats.minTemperature(b.daily())));
        out.printf(row, "Max temperature", format(WeatherStats.maxTemperature(a.daily())),
                format(WeatherStats.maxTemperature(b.daily())));
        out.printf(row, "Average", format(WeatherStats.averageTemperature(a.hourly())),
                format(WeatherStats.averageTemperature(b.hourly())));
        out.printf(row, "Rainy days", WeatherStats.rainyDays(a.daily()), WeatherStats.rainyDays(b.daily()));

        double avgA = WeatherStats.averageTemperature(a.hourly()).orElse(Double.NaN);
        double avgB = WeatherStats.averageTemperature(b.hourly()).orElse(Double.NaN);
        if (!Double.isNaN(avgA) && !Double.isNaN(avgB) && avgA != avgB) {
            out.printf("%n%s will be warmer on average.%n", avgA > avgB ? first.name() : second.name());
        }
    }

    private void favorites(String arguments) throws WeatherException {
        String[] parts = arguments.split("\\s+", 2);
        String action = parts[0].toLowerCase(Locale.ROOT);
        String city = parts.length > 1 ? parts[1].strip() : "";
        switch (action) {
            case "", "list" -> {
                List<String> all = favorites.list();
                if (all.isEmpty()) {
                    out.println("No favourites yet. Add one with 'fav add <city>'.");
                }
                all.forEach(c -> out.println("  * " + c));
            }
            case "add" -> {
                String name = resolve(requireCity(city)).name();
                out.println(favorites.add(name) ? "Added " + name : name + " is already a favourite");
                saveFavorites();
            }
            case "remove" -> {
                out.println(favorites.remove(requireCity(city)) ? "Removed " + city : city + " is not a favourite");
                saveFavorites();
            }
            default -> throw new IllegalArgumentException("Usage: fav add|remove <city> or fav list");
        }
    }

    private String requireCity(String city) {
        if (city.isBlank()) {
            throw new IllegalArgumentException("Please give a city name");
        }
        return city;
    }

    private void saveFavorites() {
        try {
            favorites.save();
        } catch (IOException e) {
            out.println("Warning: could not save favourites (" + e.getMessage() + ")");
        }
    }

    private void setUnit(String arguments) {
        unit = TemperatureUnit.parse(arguments);
        out.println("Temperatures are now shown in " + unit.symbol());
    }

    /**
     * Executes a single command line.
     *
     * @return false if the user asked to quit
     */
    boolean execute(String line) {
        String trimmed = line.strip();
        if (trimmed.isEmpty()) {
            return true;
        }
        String[] parts = trimmed.split("\\s+", 2);
        String command = parts[0].toLowerCase(Locale.ROOT);
        String arguments = parts.length > 1 ? parts[1].strip() : "";
        try {
            switch (command) {
                case "forecast" -> forecast(requireCity(arguments));
                case "compare" -> compare(arguments);
                case "fav" -> favorites(arguments);
                case "unit" -> setUnit(arguments);
                case "help" -> printUsage();
                case "quit", "exit" -> {
                    return false;
                }
                default -> out.println("Unknown command '" + command + "', type 'help' for a list");
            }
        } catch (WeatherException e) {
            out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
        return true;
    }

    public static void main(String[] args) throws IOException {
        Fetcher fetcher = new CachingFetcher(new HttpFetcher(), new ResponseCache<>(Duration.ofMinutes(10)));
        Favorites favorites = new Favorites(Favorites.defaultLocation());
        try {
            favorites.load();
        } catch (IOException e) {
            System.err.println("Could not load favourites: " + e.getMessage());
        }
        DashboardApp app = new DashboardApp(
                new GeocodingClient(fetcher), new WeatherClient(fetcher), favorites, System.out);

        if (args.length > 0) {
            app.execute(String.join(" ", args));
            return;
        }

        app.printUsage();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        while (true) {
            System.out.print("> ");
            String line = in.readLine();
            if (line == null || !app.execute(line)) {
                break;
            }
        }
        System.out.println("Bye!");
    }
}
