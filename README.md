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

## Requirements

- JDK 21 or newer (`javac` and `java` on your `PATH`)
- An internet connection for live forecasts

## Build and run

From the project root:

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out se.osman.weatherdashboard.DashboardApp
```

Without arguments the app starts an interactive prompt. You can also pass a
single command directly:

```bash
java -cp out se.osman.weatherdashboard.DashboardApp forecast Stockholm
```

## Example usage

```text
> forecast Stockholm

Stockholm, Sweden (Europe/Stockholm)
  Min / max:        -3.1°C / 4.8°C
  Average (hourly): 0.9°C
  Rainy days:       2 of 7 (6.4 mm total)
  Windiest hour:    Tue 14:00 (31.2 km/h)

Mon 23/12 | #################              2.9°C
Tue 24/12 | ############################## 4.8°C
Wed 25/12 | ##########                     1.7°C
...

> compare Stockholm Göteborg
> unit F
> fav add Uppsala
> fav list
> quit
```

| Command                 | Description                                  |
|-------------------------|----------------------------------------------|
| `forecast <city>`       | Show forecast, statistics and chart          |
| `compare <city> <city>` | Compare two cities (use a comma for names with spaces) |
| `fav add/remove <city>` | Manage favourite cities                      |
| `fav list`              | List favourite cities                        |
| `unit C` / `unit F`     | Switch temperature unit                      |
| `help`, `quit`          | Show help / exit                             |

## Running the tests

The tests use no framework and never touch the network. JSON responses are
canned strings and HTTP is replaced by a fake `Fetcher`.

```bash
javac -d out $(find src -name "*.java")
java -cp out se.osman.weatherdashboard.TestRunner
```

`TestRunner` exits with status 1 if any test fails, so it works fine in CI.

## Project structure

```text
src/main/java/se/osman/weatherdashboard/
  DashboardApp        command-line entry point
  GeocodingClient     city name -> coordinates
  WeatherClient       coordinates -> Forecast
  HttpFetcher         HTTP GET with timeouts (CachingFetcher adds a TTL cache)
  JsonParser          minimal recursive-descent JSON parser
  ForecastMapper      JSON -> Forecast / DailyForecast / HourlyReading
  WeatherStats        aggregations over a forecast
  AsciiChart          terminal bar chart
  Favorites           favourite cities stored in a text file
src/test/java/se/osman/weatherdashboard/
  TestRunner          runs every test suite
```

## Credits

Weather data and geocoding by [Open-Meteo.com](https://open-meteo.com/), free
for non-commercial use and licensed under
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
