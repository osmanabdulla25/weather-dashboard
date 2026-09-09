package se.osman.weatherdashboard;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Favourite cities, stored one per line in a plain text file. */
public class Favorites {

    private final Path file;
    private final Set<String> cities = new LinkedHashSet<>();

    public Favorites(Path file) {
        this.file = file;
    }

    /** The default location: {@code ~/.weather-dashboard/favorites.txt}. */
    public static Path defaultLocation() {
        return Path.of(System.getProperty("user.home"), ".weather-dashboard", "favorites.txt");
    }

    /** Loads favourites from disk. A missing file simply means no favourites yet. */
    public void load() throws IOException {
        cities.clear();
        if (!Files.exists(file)) {
            return;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String city = line.strip();
            if (!city.isEmpty() && !city.startsWith("#")) {
                cities.add(city);
            }
        }
    }

    public void save() throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.write(file, cities, StandardCharsets.UTF_8);
    }

    /** Adds a city, ignoring case for duplicates. Returns false if it was already a favourite. */
    public boolean add(String city) {
        if (contains(city)) {
            return false;
        }
        return cities.add(city.strip());
    }

    /** Removes a city, ignoring case. Returns false if it was not a favourite. */
    public boolean remove(String city) {
        return cities.removeIf(c -> c.equalsIgnoreCase(city.strip()));
    }

    public boolean contains(String city) {
        return cities.stream().anyMatch(c -> c.equalsIgnoreCase(city.strip()));
    }

    public List<String> list() {
        return new ArrayList<>(cities);
    }
}
