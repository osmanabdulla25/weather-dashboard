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
}
