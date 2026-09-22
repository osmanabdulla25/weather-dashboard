package se.osman.weatherdashboard;

import static se.osman.weatherdashboard.Assert.assertEquals;
import static se.osman.weatherdashboard.Assert.assertThrows;
import static se.osman.weatherdashboard.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ForecastMapperTest {

    /** A trimmed-down response in the same shape as the real Open-Meteo API. */
    private static final String RESPONSE = """
            {
              "latitude": 59.33, "longitude": 18.07,
              "timezone": "Europe/Stockholm",
              "hourly": {
                "time": ["2024-05-01T00:00", "2024-05-01T01:00", "2024-05-01T02:00"],
                "temperature_2m": [4.5, 3.9, null],
                "precipitation": [0.0, 0.2, 0.0],
                "wind_speed_10m": [10.1, 14.6, 8.0]
              },
              "daily": {
                "time": ["2024-05-01", "2024-05-02"],
                "temperature_2m_max": [12.3, 15.0],
                "temperature_2m_min": [2.1, 4.4],
                "precipitation_sum": [0.0, 3.2]
              }
            }
            """;

    private ForecastMapperTest() {
    }

    public static int run() {
        return Assert.runAll(ForecastMapperTest.class);
    }

    private static void testMapsDailyForecast() {
        Forecast forecast = ForecastMapper.fromJson(RESPONSE);
        assertEquals("Europe/Stockholm", forecast.timezone());
        assertEquals(2, forecast.daily().size());
        DailyForecast second = forecast.daily().get(1);
        assertEquals(LocalDate.of(2024, 5, 2), second.date());
        assertEquals(15.0, second.maxTemperature(), 1e-9);
        assertEquals(4.4, second.minTemperature(), 1e-9);
        assertEquals(3.2, second.precipitationSum(), 1e-9);
    }

    private static void testMapsHourlyReadingsWithMissingValues() {
        Forecast forecast = ForecastMapper.fromJson(RESPONSE);
        assertEquals(3, forecast.hourly().size());
        HourlyReading first = forecast.hourly().get(0);
        assertEquals(LocalDateTime.of(2024, 5, 1, 0, 0), first.time());
        assertEquals(10.1, first.windSpeed(), 1e-9);
        assertTrue(Double.isNaN(forecast.hourly().get(2).temperature()), "null should map to NaN");
    }

    private static void testRejectsApiErrorsAndBadJson() {
        String error = "{\"error\": true, \"reason\": \"Latitude must be in range\"}";
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ForecastMapper.fromJson(error));
        assertTrue(e.getMessage().contains("Latitude must be in range"), "message should contain reason");
        assertThrows(IllegalArgumentException.class, () -> ForecastMapper.fromJson("[1, 2, 3]"));
        assertThrows(IllegalArgumentException.class, () -> ForecastMapper.fromJson("{\"daily\": {\"time\": []}}"));
    }
}
