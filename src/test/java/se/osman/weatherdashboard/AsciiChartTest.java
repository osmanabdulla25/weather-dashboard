package se.osman.weatherdashboard;

import static se.osman.weatherdashboard.Assert.assertEquals;
import static se.osman.weatherdashboard.Assert.assertTrue;

import java.time.LocalDate;
import java.util.List;

public final class AsciiChartTest {

    private AsciiChartTest() {
    }

    public static int run() {
        return Assert.runAll(AsciiChartTest.class);
    }

    private static void testBarLengthScalesBetweenMinAndMax() {
        AsciiChart chart = new AsciiChart(10);
        assertEquals(1, chart.barLength(0, 0, 20));
        assertEquals(10, chart.barLength(20, 0, 20));
        assertEquals(6, chart.barLength(10, 0, 20));
        assertEquals(0, chart.barLength(Double.NaN, 0, 20));
        assertEquals(10, chart.barLength(5, 5, 5));
    }

    private static void testRendersOneLinePerDay() {
        LocalDate monday = LocalDate.of(2024, 5, 6);
        List<DailyForecast> days = List.of(
                new DailyForecast(monday, 10.0, 2.0, 0.0),
                new DailyForecast(monday.plusDays(1), 20.0, 8.0, 0.0));
        String[] lines = new AsciiChart(10).render(days, TemperatureUnit.CELSIUS).split("\\R");

        assertEquals(2, lines.length);
        assertEquals("Mon 06/05 | #          10.0°C", lines[0]);
        assertEquals("Tue 07/05 | ########## 20.0°C", lines[1]);
        assertTrue(new AsciiChart(5).render(List.of(), TemperatureUnit.CELSIUS).startsWith("(no data)"),
                "empty input should say no data");
    }
}
