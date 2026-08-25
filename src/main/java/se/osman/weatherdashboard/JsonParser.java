package se.osman.weatherdashboard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A minimal recursive-descent JSON parser.
 *
 * <p>Values are mapped to plain Java types: objects become {@code Map<String, Object>}
 * (keeping key order), arrays become {@code List<Object>}, numbers become {@link Double},
 * and strings, booleans and {@code null} map to {@link String}, {@link Boolean} and {@code null}.
 */
public final class JsonParser {

    /** Thrown when the input is not valid JSON. */
    public static final class ParseException extends RuntimeException {
        public ParseException(String message) {
            super(message);
        }
    }

    private final String text;
    private int pos;

    private JsonParser(String text) {
        this.text = text;
    }

    private void skipWhitespace() {
        while (pos < text.length()) {
            char c = text.charAt(pos);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') {
                return;
            }
            pos++;
        }
    }

    private char peek() {
        if (pos >= text.length()) {
            throw error("Unexpected end of input");
        }
        return text.charAt(pos);
    }

    private void expect(char expected) {
        if (peek() != expected) {
            throw error("Expected '" + expected + "' but found '" + peek() + "'");
        }
        pos++;
    }

    private ParseException error(String message) {
        return new ParseException(message + " at position " + pos);
    }

    private Double parseNumber() {
        int start = pos;
        if (peek() == '-') {
            pos++;
        }
        if (!consumeDigits()) {
            throw error("Expected digit");
        }
        if (pos < text.length() && text.charAt(pos) == '.') {
            pos++;
            if (!consumeDigits()) {
                throw error("Expected digit after decimal point");
            }
        }
        if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
            pos++;
            if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) {
                pos++;
            }
            if (!consumeDigits()) {
                throw error("Expected digit in exponent");
            }
        }
        return Double.parseDouble(text.substring(start, pos));
    }

    private boolean consumeDigits() {
        int start = pos;
        while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
            pos++;
        }
        return pos > start;
    }

    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = peek();
            pos++;
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\') {
                char escape = peek();
                pos++;
                switch (escape) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> sb.append(parseUnicodeEscape());
                    default -> throw error("Invalid escape character '" + escape + "'");
                }
            } else if (c < 0x20) {
                throw error("Unescaped control character in string");
            } else {
                sb.append(c);
            }
        }
    }

    /** Reads the four hex digits following a backslash-u escape. */
    private char parseUnicodeEscape() {
        if (pos + 4 > text.length()) {
            throw error("Truncated unicode escape");
        }
        int value = 0;
        for (int i = 0; i < 4; i++) {
            int digit = Character.digit(text.charAt(pos + i), 16);
            if (digit < 0) {
                throw error("Invalid hex digit in unicode escape");
            }
            value = value * 16 + digit;
        }
        pos += 4;
        return (char) value;
    }

    private Object parseLiteral() {
        if (text.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        }
        if (text.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        if (text.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        throw error("Unexpected character '" + peek() + "'");
    }

    private Object parseValue() {
        skipWhitespace();
        char c = peek();
        Object value = switch (c) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            default -> (c == '-' || Character.isDigit(c)) ? parseNumber() : parseLiteral();
        };
        skipWhitespace();
        return value;
    }

    private Map<String, Object> parseObject() {
        expect('{');
        Map<String, Object> result = new LinkedHashMap<>();
        skipWhitespace();
        if (peek() == '}') {
            pos++;
            return result;
        }
        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            expect(':');
            result.put(key, parseValue());
            char next = peek();
            if (next == '}') {
                pos++;
                return result;
            }
            if (next != ',') {
                throw error("Expected ',' or '}' in object");
            }
            pos++;
        }
    }

    private List<Object> parseArray() {
        expect('[');
        List<Object> result = new ArrayList<>();
        skipWhitespace();
        if (peek() == ']') {
            pos++;
            return result;
        }
        while (true) {
            result.add(parseValue());
            char next = peek();
            if (next == ']') {
                pos++;
                return result;
            }
            if (next != ',') {
                throw error("Expected ',' or ']' in array");
            }
            pos++;
        }
    }

    /**
     * Parses a complete JSON document.
     *
     * @param json the JSON text
     * @return the parsed value (Map, List, Double, String, Boolean or null)
     * @throws ParseException if the text is not valid JSON
     */
    public static Object parse(String json) {
        if (json == null) {
            throw new ParseException("Input is null");
        }
        JsonParser parser = new JsonParser(json);
        Object value = parser.parseValue();
        if (parser.pos != json.length()) {
            throw parser.error("Unexpected trailing data");
        }
        return value;
    }
}
