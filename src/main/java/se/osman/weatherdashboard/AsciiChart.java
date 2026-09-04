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
}
