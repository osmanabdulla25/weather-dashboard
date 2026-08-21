package se.osman.weatherdashboard;

import java.time.LocalDateTime;

/**
 * Weather values for a single hour. Missing values are represented as {@link Double#NaN}.
 *
 * @param time          local time of the reading
 * @param temperature   air temperature at 2 m in °C
 * @param precipitation precipitation in mm
 * @param windSpeed     wind speed at 10 m in km/h
 */
public record HourlyReading(LocalDateTime time, double temperature, double precipitation, double windSpeed) {
}
