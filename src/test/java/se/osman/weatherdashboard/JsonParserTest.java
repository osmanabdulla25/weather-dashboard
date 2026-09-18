package se.osman.weatherdashboard;

import static se.osman.weatherdashboard.Assert.assertEquals;
import static se.osman.weatherdashboard.Assert.assertThrows;
import static se.osman.weatherdashboard.Assert.assertTrue;

import java.util.List;
import java.util.Map;

public final class JsonParserTest {

    private JsonParserTest() {
    }

    public static int run() {
        return Assert.runAll(JsonParserTest.class);
    }

    private static void testParsesSimpleObject() {
        Object result = JsonParser.parse("{\"name\": \"Stockholm\", \"count\": 3}");
        assertTrue(result instanceof Map, "expected a Map");
        Map<?, ?> map = (Map<?, ?>) result;
        assertEquals("Stockholm", map.get("name"));
        assertEquals(3.0, map.get("count"));
        assertEquals(List.of("name", "count"), List.copyOf(map.keySet()));
    }
}
