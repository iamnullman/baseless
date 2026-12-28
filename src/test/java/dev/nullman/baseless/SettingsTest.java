package dev.nullman.baseless;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {

    @TempDir
    Path folder;

    @Test
    void remembersAndFallsBackToProtected() throws Exception {
        Path file = folder.resolve("config/baseless.json");
        assertEquals(Look.NATURAL, Settings.load(file));
        for (Look look : Look.values()) {
            Settings.save(file, look);
            assertEquals(look, Settings.load(file));
        }
        for (String broken : new String[] {"", "{", "{\"look\": \"sideways\"}", "[]", "{\"look\": null}"}) {
            Files.writeString(file, broken);
            assertEquals(Look.NATURAL, Settings.load(file), broken);
        }
    }
}
