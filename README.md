# Weather Dashboard

A small command-line weather dashboard written in plain Java 21. It looks up
cities by name, fetches forecasts from the free [Open-Meteo](https://open-meteo.com/)
API and presents them as a compact summary with an ASCII temperature chart,
right in your terminal.

The project deliberately uses **only the Java standard library**: HTTP is done
with `java.net.http.HttpClient` and JSON is handled by a small hand-written
recursive-descent parser. No Maven, no Gradle, no dependencies.

## Features

- **City search** via the Open-Meteo geocoding API (`forecast Stockholm`)
- **7-day forecast** with daily min/max temperature and precipitation
- **Statistics**: min/max/average temperature, rainy days, total precipitation
  and the windiest hour of the week
- **ASCII bar chart** of the daily maximum temperature
- **Compare two cities** side by side (`compare Stockholm Göteborg`)
- **Celsius or Fahrenheit** (`unit F`)
- **Favourite cities** saved to `~/.weather-dashboard/favorites.txt`
- **In-memory response cache** with a 10 minute TTL, so repeated lookups are instant
- **Graceful error handling** when the network is down or a city can't be found
