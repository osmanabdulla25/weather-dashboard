package se.osman.weatherdashboard;

import static se.osman.weatherdashboard.Assert.assertEquals;
import static se.osman.weatherdashboard.Assert.assertFalse;
import static se.osman.weatherdashboard.Assert.assertThrows;
import static se.osman.weatherdashboard.Assert.assertTrue;

import java.util.Optional;

public final class GeocodingClientTest {

    private GeocodingClientTest() {
    }

    public static int run() {
        return Assert.runAll(GeocodingClientTest.class);
    }

    private static void testParsesFirstResult() throws WeatherException {
        String json = """
                {"results": [{"id": 2673730, "name": "Stockholm", "latitude": 59.32938,
                  "longitude": 18.06871, "country": "Sweden"}], "generationtime_ms": 0.5}
                """;
        String[] requested = new String[1];
        GeocodingClient client = new GeocodingClient(url -> {
            requested[0] = url;
            return json;
        });
        Optional<City> city = client.search("Stockholm");

        assertTrue(city.isPresent(), "expected a city");
        assertEquals("Stockholm, Sweden", city.get().displayName());
        assertEquals(59.32938, city.get().coordinates().latitude(), 1e-9);
        assertTrue(requested[0].contains("name=Stockholm&count=1"), "unexpected URL " + requested[0]);
    }

    private static void testHandlesNoResultsAndFailures() throws WeatherException {
        GeocodingClient empty = new GeocodingClient(url -> "{\"generationtime_ms\": 0.3}");
        assertFalse(empty.search("Nowhereville").isPresent(), "expected no match");

        GeocodingClient offline = new GeocodingClient(url -> {
            throw new WeatherException("Network down");
        });
        assertThrows(WeatherException.class, () -> offline.search("Stockholm"));

        GeocodingClient garbage = new GeocodingClient(url -> "<html>oops</html>");
        assertThrows(WeatherException.class, () -> garbage.search("Stockholm"));
    }
}
