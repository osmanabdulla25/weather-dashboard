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

    private static void testParsesNestedArraysAndObjects() {
        Map<?, ?> map = (Map<?, ?>) JsonParser.parse(" { \"a\" : [1, [2, 3], {\"b\": []}], \"c\": {} } ");
        List<?> a = (List<?>) map.get("a");
        assertEquals(3, a.size());
        assertEquals(List.of(2.0, 3.0), a.get(1));
        assertEquals(Map.of("b", List.of()), a.get(2));
        assertEquals(Map.of(), map.get("c"));
    }

    private static void testParsesNumbers() {
        assertEquals(-12.5, JsonParser.parse("-12.5"));
        assertEquals(0.0, JsonParser.parse("0"));
        assertEquals(1500.0, JsonParser.parse("1.5e3"));
        assertEquals(0.025, JsonParser.parse("2.5E-2"));
    }

    private static void testParsesStringEscapes() {
        assertEquals("line\nbreak", JsonParser.parse("\"line\\nbreak\""));
        assertEquals("tab\there", JsonParser.parse("\"tab\\there\""));
        assertEquals("quote \" and \\ slash /", JsonParser.parse("\"quote \\\" and \\\\ slash \\/\""));
        assertEquals("Göteborg", JsonParser.parse("\"G\\u00f6teborg\""));
    }

    private static void testParsesLiterals() {
        assertEquals(Boolean.TRUE, JsonParser.parse("true"));
        assertEquals(Boolean.FALSE, JsonParser.parse("false"));
        assertEquals(null, JsonParser.parse("null"));
        List<?> list = (List<?>) JsonParser.parse("[true, null, false]");
        assertEquals(3, list.size());
        assertEquals(null, list.get(1));
    }

    private static void testRejectsMalformedInput() {
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse(""));
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse("{\"a\": 1"));
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse("[1, 2,]"));
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse("{\"a\" 1}"));
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse("\"unterminated"));
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse("tru"));
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse("1 2"));
        assertThrows(JsonParser.ParseException.class, () -> JsonParser.parse("\"bad \\x escape\""));
    }
}
