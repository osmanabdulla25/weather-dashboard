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
}
