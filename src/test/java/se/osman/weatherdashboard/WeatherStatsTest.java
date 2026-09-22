package se.osman.weatherdashboard;

import static se.osman.weatherdashboard.Assert.assertEquals;
import static se.osman.weatherdashboard.Assert.assertFalse;
import static se.osman.weatherdashboard.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public final class WeatherStatsTest {

    private static final LocalDate DAY = LocalDate.of(2024, 5, 1);

    private static final List<DailyForecast> DAYS = List.of(
            new DailyForecast(DAY, 12.0, 3.0, 0.0),
            new DailyForecast(DAY.plusDays(1), 18.5, 7.5, 4.2),
            new DailyForecast(DAY.plusDays(2), Double.NaN, -1.5, 1.0));

    private static final List<HourlyReading> HOURS = List.of(
            new HourlyReading(DAY.atTime(0, 0), 4.0, 0.0, 12.0),
            new HourlyReading(DAY.atTime(1, 0), 6.0, 0.1, 27.5),
            new HourlyReading(DAY.atTime(2, 0), Double.NaN, 0.0, Double.NaN),
            new HourlyReading(DAY.atTime(3, 0), 8.0, 0.0, 15.0));

    private WeatherStatsTest() {
    }

    public static int run() {
        return Assert.runAll(WeatherStatsTest.class);
    }

    private static void testMinAndMaxIgnoreMissingValues() {
        assertEquals(-1.5, WeatherStats.minTemperature(DAYS).getAsDouble(), 1e-9);
        assertEquals(18.5, WeatherStats.maxTemperature(DAYS).getAsDouble(), 1e-9);
        assertFalse(WeatherStats.maxTemperature(List.of()).isPresent(), "empty list has no max");
    }

    private static void testAverageTemperature() {
        assertEquals(6.0, WeatherStats.averageTemperature(HOURS).getAsDouble(), 1e-9);
    }

    private static void testRainyDaysAndWindiestHour() {
        assertEquals(2L, WeatherStats.rainyDays(DAYS));
        assertEquals(5.2, WeatherStats.totalPrecipitation(DAYS), 1e-9);
        Optional<HourlyReading> windiest = WeatherStats.windiestHour(HOURS);
        assertTrue(windiest.isPresent(), "expected a windiest hour");
        assertEquals(LocalDateTime.of(2024, 5, 1, 1, 0), windiest.get().time());
    }
}
