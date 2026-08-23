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
}
