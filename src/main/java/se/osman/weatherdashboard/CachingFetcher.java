package se.osman.weatherdashboard;

import java.util.Objects;
import java.util.Optional;

/** Decorates another {@link Fetcher} with a {@link ResponseCache}, keyed by URL. */
public class CachingFetcher implements Fetcher {

    private final Fetcher delegate;
    private final ResponseCache<String> cache;

    public CachingFetcher(Fetcher delegate, ResponseCache<String> cache) {
        this.delegate = Objects.requireNonNull(delegate);
        this.cache = Objects.requireNonNull(cache);
    }

    @Override
    public String get(String url) throws WeatherException {
        Optional<String> cached = cache.get(url);
        if (cached.isPresent()) {
            return cached.get();
        }
        String body = delegate.get(url);
        cache.put(url, body);
        return body;
    }
}
