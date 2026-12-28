package dev.nullman.baseless;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class Settings {

    private static final Logger LOGGER = LoggerFactory.getLogger("Baseless");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Look look;

    /** Anything unreadable means protected. */
    static Look load(Path file) {
        try {
            Settings settings = GSON.fromJson(Files.readString(file), Settings.class);
            if (settings != null && settings.look != null) {
                return settings.look;
            }
        } catch (NoSuchFileException ignored) {
            // First start.
        } catch (IOException | JsonParseException exception) {
            LOGGER.warn("Could not read {}: {}", file, exception.getMessage());
        }
        return Look.NATURAL;
    }

    static void save(Path file, Look look) {
        Settings settings = new Settings();
        settings.look = look;
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(temporary, GSON.toJson(settings));
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            LOGGER.error("Could not save {}", file, exception);
        }
    }
}
