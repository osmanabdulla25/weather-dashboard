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

    static List<DailyForecast> toDaily(Map<String, Object> daily) {
        List<Object> dates = array(daily, "time");
        List<Object> max = array(daily, "temperature_2m_max");
        List<Object> min = array(daily, "temperature_2m_min");
        List<Object> precipitation = array(daily, "precipitation_sum");

        List<DailyForecast> result = new ArrayList<>(dates.size());
        for (int i = 0; i < dates.size(); i++) {
            LocalDate date = LocalDate.parse((String) dates.get(i));
            result.add(new DailyForecast(date, number(max, i), number(min, i), number(precipitation, i)));
        }
        return result;
    }

    static List<HourlyReading> toHourly(Map<String, Object> hourly) {
        List<Object> times = array(hourly, "time");
        List<Object> temperature = array(hourly, "temperature_2m");
        List<Object> precipitation = array(hourly, "precipitation");
        List<Object> wind = array(hourly, "wind_speed_10m");

        List<HourlyReading> result = new ArrayList<>(times.size());
        for (int i = 0; i < times.size(); i++) {
            LocalDateTime time = LocalDateTime.parse((String) times.get(i));
            result.add(new HourlyReading(time, number(temperature, i), number(precipitation, i), number(wind, i)));
        }
        return result;
    }

    /**
     * Parses a forecast response.
     *
     * @throws IllegalArgumentException if the JSON is malformed or the API reported an error
     */
    public static Forecast fromJson(String json) {
        Map<String, Object> root = object(JsonParser.parse(json), "root");
        if (Boolean.TRUE.equals(root.get("error"))) {
            throw new IllegalArgumentException("API error: " + root.getOrDefault("reason", "unknown"));
        }
        String timezone = root.get("timezone") instanceof String tz ? tz : "GMT";
        List<DailyForecast> daily = root.containsKey("daily")
                ? toDaily(object(root.get("daily"), "daily"))
                : List.of();
        List<HourlyReading> hourly = root.containsKey("hourly")
                ? toHourly(object(root.get("hourly"), "hourly"))
                : List.of();
        return new Forecast(timezone, daily, hourly);
    }
}
