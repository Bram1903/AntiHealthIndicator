package com.deathmotion.antihealthindicator.settings;

import com.deathmotion.antihealthindicator.Log;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class SettingsFile {
    private static final String NAME = "config.yml";
    private static final float MOST_HEALTH = Integer.MAX_VALUE;

    private final Path file;
    private final Log logger;

    public SettingsFile(Path folder, Log logger) {
        this.file = folder.resolve(NAME);
        this.logger = logger;
    }

    public Settings load() {
        try {
            writeDefaultIfMissing();
            return read(YamlValues.parse(Files.readAllLines(file, StandardCharsets.UTF_8)));
        } catch (IOException e) {
            logger.warning("Cannot read " + NAME + ", so the defaults apply: " + e.getMessage());
            return Settings.DEFAULTS;
        }
    }

    public Settings read(YamlValues values) {
        Settings defaults = Settings.DEFAULTS;
        return new Settings(
                updateCheck(values, defaults.updateCheck()),
                bool(values, "spoof.food-saturation.enabled", defaults.saturation()),
                bool(values, "spoof.gamemode.enabled", defaults.gameMode()),
                bool(values, "spoof.team-scoreboard.enabled", defaults.scoreboard()),
                entities(values, defaults.entities()),
                items(values, defaults.items()),
                bool(values, "spoof.attributes.enabled", defaults.attributes()));
    }

    private Settings.UpdateCheck updateCheck(YamlValues values, Settings.UpdateCheck defaults) {
        return new Settings.UpdateCheck(
                bool(values, "update-checker.enabled", defaults.enabled()),
                bool(values, "update-checker.print-to-console", defaults.printToConsole()),
                bool(values, "update-checker.notify-in-game", defaults.notifyInGame()));
    }

    private Settings.Entities entities(YamlValues values, Settings.Entities defaults) {
        String section = "spoof.entity-data.";
        return new Settings.Entities(
                bool(values, section + "enabled", defaults.enabled()),
                bool(values, section + "players-only.enabled", defaults.playersOnly()),
                bool(values, section + "air-ticks.enabled", defaults.air()),
                bool(values, section + "health.enabled", defaults.health()),
                healthValue(values, section + "health.spoof-value", defaults.healthValue()),
                bool(values, section + "health.randomize", defaults.randomHealth()),
                bool(values, section + "absorption.enabled", defaults.absorption()),
                bool(values, section + "xp.enabled", defaults.score()));
    }

    private Settings.Items items(YamlValues values, Settings.Items defaults) {
        String section = "spoof.entity-data.items.";
        return new Settings.Items(
                bool(values, section + "enabled", defaults.enabled()),
                bool(values, section + "stack-amount.enabled", defaults.count()),
                bool(values, section + "durability.enabled", defaults.durability()),
                bool(values, section + "enchantments.enabled", defaults.enchantments()));
    }

    private boolean bool(YamlValues values, String path, boolean fallback) {
        String value = values.get(path);
        if (value == null) {
            return fallback;
        }
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "true", "yes", "on" -> true;
            case "false", "no", "off" -> false;
            default -> unreadable(path, value, fallback);
        };
    }

    private float healthValue(YamlValues values, String path, float fallback) {
        String value = values.get(path);
        if (value == null) {
            return fallback;
        }
        try {
            float health = Float.parseFloat(value);
            if (health >= 1 && health <= MOST_HEALTH) {
                return health;
            }
        } catch (NumberFormatException ignored) {
            // read below as any other value out of range
        }
        return unreadable(path, value, fallback);
    }

    private <T> T unreadable(String path, String value, T fallback) {
        logger.warning("Cannot use " + path + ": " + value + ", so " + fallback + " applies");
        return fallback;
    }

    private void writeDefaultIfMissing() throws IOException {
        if (Files.exists(file)) {
            return;
        }
        try (InputStream bundled = SettingsFile.class.getResourceAsStream("/" + NAME)) {
            if (bundled == null) {
                throw new IOException("the jar holds no " + NAME);
            }
            Files.createDirectories(file.getParent());
            Files.copy(bundled, file);
        }
    }
}
