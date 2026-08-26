package se.osman.weatherdashboard;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Converts Open-Meteo forecast JSON into {@link Forecast} models. */
public final class ForecastMapper {

    private ForecastMapper() {
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> object(Object value, String name) {
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        throw new IllegalArgumentException("Expected a JSON object for '" + name + "'");
    }

    @SuppressWarnings("unchecked")
    static List<Object> array(Map<String, Object> parent, String key) {
        if (parent.get(key) instanceof List<?> list) {
            return (List<Object>) list;
        }
        throw new IllegalArgumentException("Missing array '" + key + "'");
    }

    /** Returns the number at {@code index}, or NaN if it is missing or null. */
    static double number(List<Object> values, int index) {
        Object value = index < values.size() ? values.get(index) : null;
        return value instanceof Number n ? n.doubleValue() : Double.NaN;
    }
}
