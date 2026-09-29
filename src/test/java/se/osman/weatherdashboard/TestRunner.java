package se.osman.weatherdashboard;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntSupplier;

/** Runs every test suite and exits with status 1 if anything failed. */
public final class TestRunner {

    private TestRunner() {
    }

    public static void main(String[] args) {
        Map<String, IntSupplier> suites = new LinkedHashMap<>();
        suites.put("JsonParserTest", JsonParserTest::run);
        suites.put("ForecastMapperTest", ForecastMapperTest::run);
        suites.put("WeatherStatsTest", WeatherStatsTest::run);
        suites.put("AsciiChartTest", AsciiChartTest::run);
        suites.put("ResponseCacheTest", ResponseCacheTest::run);
        suites.put("GeocodingClientTest", GeocodingClientTest::run);
        suites.put("TemperatureUnitTest", TemperatureUnitTest::run);

        int failures = 0;
        for (Map.Entry<String, IntSupplier> suite : suites.entrySet()) {
            System.out.println(suite.getKey());
            failures += suite.getValue().getAsInt();
        }

        if (failures > 0) {
            System.out.println(failures + " test(s) FAILED");
            System.exit(1);
        }
        System.out.println("All tests passed");
    }
}
