# Weather Dashboard

A small command-line weather dashboard written in plain Java 21. It looks up
cities by name, fetches forecasts from the free [Open-Meteo](https://open-meteo.com/)
API and presents them as a compact summary with an ASCII temperature chart,
right in your terminal.

The project deliberately uses **only the Java standard library**: HTTP is done
with `java.net.http.HttpClient` and JSON is handled by a small hand-written
recursive-descent parser. No Maven, no Gradle, no dependencies.
