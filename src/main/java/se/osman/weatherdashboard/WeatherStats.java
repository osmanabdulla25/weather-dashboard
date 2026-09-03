package se.osman.weatherdashboard;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/** Simple aggregations over forecast data. Missing (NaN) values are ignored. */
public final class WeatherStats {

    /** A day with at least this much precipitation (mm) counts as rainy. */
    public static final double RAINY_DAY_THRESHOLD_MM = 1.0;

    private WeatherStats() {
    }

    /** Lowest daily minimum temperature. */
    public static OptionalDouble minTemperature(List<DailyForecast> days) {
        return days.stream()
                .mapToDouble(DailyForecast::minTemperature)
                .filter(v -> !Double.isNaN(v))
                .min();
    }

    /** Highest daily maximum temperature. */
    public static OptionalDouble maxTemperature(List<DailyForecast> days) {
        return days.stream()
                .mapToDouble(DailyForecast::maxTemperature)
                .filter(v -> !Double.isNaN(v))
                .max();
    }

    /** Average of all hourly temperatures. */
    public static OptionalDouble averageTemperature(List<HourlyReading> hours) {
        return hours.stream()
                .mapToDouble(HourlyReading::temperature)
                .filter(v -> !Double.isNaN(v))
                .average();
    }

    /** Number of days with at least {@link #RAINY_DAY_THRESHOLD_MM} of precipitation. */
    public static long rainyDays(List<DailyForecast> days) {
        return days.stream()
                .filter(d -> d.precipitationSum() >= RAINY_DAY_THRESHOLD_MM)
                .count();
    }

    /** Sum of the daily precipitation in mm. */
    public static double totalPrecipitation(List<DailyForecast> days) {
        return days.stream()
                .mapToDouble(DailyForecast::precipitationSum)
                .filter(v -> !Double.isNaN(v))
                .sum();
    }

    /** The hour with the highest wind speed, or empty if there is no wind data. */
    public static Optional<HourlyReading> windiestHour(List<HourlyReading> hours) {
        return hours.stream()
                .filter(h -> !Double.isNaN(h.windSpeed()))
                .max(Comparator.comparingDouble(HourlyReading::windSpeed));
    }
}
