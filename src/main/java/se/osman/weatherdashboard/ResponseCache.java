package se.osman.weatherdashboard;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongSupplier;

/**
 * A small thread-safe in-memory cache where every entry expires after a fixed time-to-live.
 *
 * @param <V> the type of cached values
 */
public class ResponseCache<V> {

    private record Entry<V>(V value, long expiresAt) {
    }

    private final Map<String, Entry<V>> entries = new HashMap<>();
    private final long ttlMillis;
    private final LongSupplier clock;

    public ResponseCache(Duration ttl) {
        this(ttl, System::currentTimeMillis);
    }

    /**
     * @param ttl   how long entries stay valid
     * @param clock returns the current time in milliseconds (injectable for tests)
     */
    public ResponseCache(Duration ttl, LongSupplier clock) {
        if (ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("TTL must be positive");
        }
        this.ttlMillis = ttl.toMillis();
        this.clock = clock;
    }
}
