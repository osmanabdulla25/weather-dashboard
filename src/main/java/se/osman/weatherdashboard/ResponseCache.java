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

    public synchronized void put(String key, V value) {
        entries.put(key, new Entry<>(value, clock.getAsLong() + ttlMillis));
    }

    /** Returns the cached value, or empty if it is missing or has expired. */
    public synchronized Optional<V> get(String key) {
        Entry<V> entry = entries.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (clock.getAsLong() >= entry.expiresAt()) {
            entries.remove(key);
            return Optional.empty();
        }
        return Optional.ofNullable(entry.value());
    }

    /** Removes all expired entries. */
    public synchronized void evictExpired() {
        long now = clock.getAsLong();
        entries.values().removeIf(entry -> now >= entry.expiresAt());
    }

    /** Number of entries that are still valid. */
    public synchronized int size() {
        evictExpired();
        return entries.size();
    }

    public synchronized void clear() {
        entries.clear();
    }
}
