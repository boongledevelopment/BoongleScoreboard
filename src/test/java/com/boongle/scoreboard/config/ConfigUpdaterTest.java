package com.boongle.scoreboard.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigUpdaterTest {

    @TempDir
    Path tempDir;

    @Test
    void insertsNewKeysAtRightPositionPreservingValues() throws Exception {
        String oldConfig = """
                scoreboard:
                  hide-numbers: false
                  title-animation-ticks: 40
                """;
        String newDefault = """
                scoreboard:
                  hide-numbers: true
                  # New option inserted in middle
                  custom-font-mode: true
                  title-animation-ticks: 20
                """;

        File target = tempDir.resolve("config.yml").toFile();
        Files.writeString(target.toPath(), oldConfig, StandardCharsets.UTF_8);

        boolean modified = ConfigUpdater.update(
                new ByteArrayInputStream(newDefault.getBytes(StandardCharsets.UTF_8)),
                target
        );

        assertTrue(modified);
        String result = Files.readString(target.toPath(), StandardCharsets.UTF_8);
        YamlConfiguration loaded = YamlConfiguration.loadConfiguration(target);

        assertFalse(loaded.getBoolean("scoreboard.hide-numbers"));
        assertTrue(loaded.getBoolean("scoreboard.custom-font-mode"));
        assertEquals(40, loaded.getInt("scoreboard.title-animation-ticks"));
        assertTrue(result.indexOf("hide-numbers:") < result.indexOf("custom-font-mode:"));
        assertTrue(result.indexOf("custom-font-mode:") < result.indexOf("title-animation-ticks:"));
    }
}
