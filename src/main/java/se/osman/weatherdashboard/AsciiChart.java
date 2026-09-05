package se.osman.weatherdashboard;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Renders daily maximum temperatures as a horizontal bar chart, for example:
 * <pre>
 * Mon 06/05 | ##########           12.3°C
 * Tue 07/05 | #################### 15.0°C
 * </pre>
 */
public class AsciiChart {

    private static final char BAR = '#';
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.ENGLISH);

    private final int width;

    /** @param width the length in characters of the longest bar */
    public AsciiChart(int width) {
        if (width < 1) {
            throw new IllegalArgumentException("Width must be positive");
        }
        this.width = width;
    }

    /**
     * Scales {@code value} to a bar length between 1 and {@code width}.
     * NaN gives an empty bar and a flat range gives full bars.
     */
    int barLength(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return 0;
        }
        if (max <= min) {
            return width;
        }
        double fraction = (value - min) / (max - min);
        return 1 + (int) Math.round(fraction * (width - 1));
    }

    /** Renders one line per day. The bars are relative to the coldest and warmest day. */
    public String render(List<DailyForecast> days, TemperatureUnit unit) {
        if (days.isEmpty()) {
            return "(no data)" + System.lineSeparator();
        }
        double min = days.stream().mapToDouble(DailyForecast::maxTemperature)
                .filter(v -> !Double.isNaN(v)).min().orElse(0);
        double max = days.stream().mapToDouble(DailyForecast::maxTemperature)
                .filter(v -> !Double.isNaN(v)).max().orElse(0);

        StringBuilder sb = new StringBuilder();
        for (DailyForecast day : days) {
            int length = barLength(day.maxTemperature(), min, max);
            sb.append(DAY_FORMAT.format(day.date()))
                    .append(" | ")
                    .append(String.valueOf(BAR).repeat(length))
                    .append(" ".repeat(width - length))
                    .append(' ')
                    .append(unit.format(day.maxTemperature()))
                    .append(System.lineSeparator());
        }
        return sb.toString();
    }
}
