package se.osman.weatherdashboard;

import java.time.LocalDate;

/**
 * Aggregated forecast for one day. Missing values are represented as {@link Double#NaN}.
 *
 * @param date             the local date
 * @param maxTemperature   daily maximum temperature in °C
 * @param minTemperature   daily minimum temperature in °C
 * @param precipitationSum total precipitation in mm
 */
public record DailyForecast(LocalDate date, double maxTemperature, double minTemperature, double precipitationSum) {
}
