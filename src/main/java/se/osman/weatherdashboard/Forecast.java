package se.osman.weatherdashboard;

import java.util.List;

/**
 * A complete forecast for one location.
 *
 * @param timezone the timezone the times are expressed in, e.g. {@code Europe/Stockholm}
 * @param daily    one entry per day
 * @param hourly   one entry per hour
 */
public record Forecast(String timezone, List<DailyForecast> daily, List<HourlyReading> hourly) {

    public Forecast {
        daily = List.copyOf(daily);
        hourly = List.copyOf(hourly);
    }
}
