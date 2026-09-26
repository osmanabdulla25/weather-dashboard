package se.osman.weatherdashboard;

import static se.osman.weatherdashboard.Assert.assertEquals;
import static se.osman.weatherdashboard.Assert.assertFalse;

import java.time.Duration;
import java.util.Optional;

public final class ResponseCacheTest {

    private ResponseCacheTest() {
    }

    public static int run() {
        return Assert.runAll(ResponseCacheTest.class);
    }

    private static void testReturnsCachedValueBeforeExpiry() {
        long[] now = {1_000};
        ResponseCache<String> cache = new ResponseCache<>(Duration.ofSeconds(60), () -> now[0]);
        cache.put("key", "value");
        now[0] += 59_999;
        assertEquals(Optional.of("value"), cache.get("key"));
        assertEquals(Optional.empty(), cache.get("other"));
    }
}
