package se.osman.weatherdashboard;

import static se.osman.weatherdashboard.Assert.assertEquals;
import static se.osman.weatherdashboard.Assert.assertThrows;

public final class TemperatureUnitTest {

    private TemperatureUnitTest() {
    }

    public static int run() {
        return Assert.runAll(TemperatureUnitTest.class);
    }

    private static void testConvertsCelsiusToFahrenheit() {
        assertEquals(32.0, TemperatureUnit.FAHRENHEIT.fromCelsius(0), 1e-9);
        assertEquals(212.0, TemperatureUnit.FAHRENHEIT.fromCelsius(100), 1e-9);
        assertEquals(-40.0, TemperatureUnit.FAHRENHEIT.fromCelsius(-40), 1e-9);
        assertEquals(21.5, TemperatureUnit.CELSIUS.fromCelsius(21.5), 1e-9);
        assertEquals("70.7°F", TemperatureUnit.FAHRENHEIT.format(21.5));
        assertEquals("n/a", TemperatureUnit.CELSIUS.format(Double.NaN));
    }

    private static void testParsesUserInput() {
        assertEquals(TemperatureUnit.CELSIUS, TemperatureUnit.parse("c"));
        assertEquals(TemperatureUnit.FAHRENHEIT, TemperatureUnit.parse(" F "));
        assertEquals(TemperatureUnit.FAHRENHEIT, TemperatureUnit.parse("fahrenheit"));
        assertThrows(IllegalArgumentException.class, () -> TemperatureUnit.parse("K"));
    }
}
