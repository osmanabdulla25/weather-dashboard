package se.osman.weatherdashboard;

import java.util.Locale;

/** Temperature units the dashboard can display. All data is stored internally in Celsius. */
public enum TemperatureUnit {
    CELSIUS("°C"),
    FAHRENHEIT("°F");

    private final String symbol;

    TemperatureUnit(String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }

    /** Converts a Celsius value to this unit. */
    public double fromCelsius(double celsius) {
        return this == CELSIUS ? celsius : celsius * 9.0 / 5.0 + 32.0;
    }

    /** Formats a Celsius value in this unit with one decimal, e.g. {@code "21.5°C"}. */
    public String format(double celsius) {
        if (Double.isNaN(celsius)) {
            return "n/a";
        }
        return String.format(Locale.ROOT, "%.1f%s", fromCelsius(celsius), symbol);
    }

    /** Parses user input such as {@code "C"}, {@code "f"} or {@code "fahrenheit"}. */
    public static TemperatureUnit parse(String text) {
        String value = text == null ? "" : text.strip().toUpperCase(Locale.ROOT);
        return switch (value) {
            case "C", "CELSIUS" -> CELSIUS;
            case "F", "FAHRENHEIT" -> FAHRENHEIT;
            default -> throw new IllegalArgumentException("Unknown unit '" + text + "', use C or F");
        };
    }
}
