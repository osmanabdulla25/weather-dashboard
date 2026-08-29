package se.osman.weatherdashboard;

/**
 * Fetches the body of a URL as text. Abstracted so the clients can be tested
 * without network access and so caching can be layered on top.
 */
@FunctionalInterface
public interface Fetcher {

    /**
     * @param url the URL to GET
     * @return the response body
     * @throws WeatherException if the request fails
     */
    String get(String url) throws WeatherException;
}
