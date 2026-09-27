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

    private static void testEntriesExpireAfterTtl() {
        long[] now = {0};
        ResponseCache<String> cache = new ResponseCache<>(Duration.ofSeconds(10), () -> now[0]);
        cache.put("a", "1");
        now[0] = 5_000;
        cache.put("b", "2");
        assertEquals(2, cache.size());
        now[0] = 10_000;
        assertFalse(cache.get("a").isPresent(), "a should have expired");
        assertEquals(1, cache.size());
    }

    private static void testCachingFetcherOnlyCallsDelegateOnce() throws WeatherException {
        int[] calls = {0};
        Fetcher counting = url -> {
            calls[0]++;
            return "body of " + url;
        };
        Fetcher fetcher = new CachingFetcher(counting, new ResponseCache<>(Duration.ofMinutes(1)));
        assertEquals("body of x", fetcher.get("x"));
        assertEquals("body of x", fetcher.get("x"));
        assertEquals(1, calls[0]);
    }
}
