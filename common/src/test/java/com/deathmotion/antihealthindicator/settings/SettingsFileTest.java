package com.deathmotion.antihealthindicator.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.deathmotion.antihealthindicator.Fakes;
import com.deathmotion.antihealthindicator.Log;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SettingsFileTest {
    private final List<String> warnings = new ArrayList<>();
    private final SettingsFile file = new SettingsFile(Path.of("unused"), logger());

    @Test
    void theFileOfTheLastReleaseReadsAsItMeant() throws IOException {
        Settings settings = file.read(YamlValues.parse(lines("/config-2.5.1.yml")));
        assertEquals(Settings.DEFAULTS, settings);
        assertEquals(List.of(), warnings);
    }

    @Test
    void theBundledFileHoldsTheDefaults() throws IOException {
        assertEquals(Settings.DEFAULTS, file.read(YamlValues.parse(lines("/config.yml"))));
        assertEquals(List.of(), warnings);
    }

    @Test
    void eachKeyIsReadAtItsPlace() {
        Settings settings = file.read(YamlValues.parse(List.of(
                "spoof:",
                "  food-saturation:",
                "    enabled: true # a comment",
                "  entity-data:",
                "    players-only:",
                "      enabled: yes",
                "    health:",
                "      spoof-value: '7.5'",
                "      randomize: false",
                "    items:",
                "      durability:",
                "        enabled: false",
                "  attributes:",
                "    enabled: false")));
        assertEquals(true, settings.saturation());
        assertEquals(true, settings.entities().playersOnly());
        assertEquals(7.5f, settings.entities().healthValue());
        assertEquals(false, settings.entities().randomHealth());
        assertEquals(false, settings.items().durability());
        assertEquals(true, settings.items().count());
        assertEquals(false, settings.attributes());
        assertEquals(List.of(), warnings);
    }

    @Test
    void aValueThatCannotBeUsedKeepsItsDefaultAndSaysSo() {
        Settings settings = file.read(YamlValues.parse(List.of(
                "spoof:",
                "  gamemode:",
                "    enabled: maybe",
                "  entity-data:",
                "    health:",
                "      spoof-value: 0")));
        assertEquals(true, settings.gameMode());
        assertEquals(20.0f, settings.entities().healthValue());
        assertEquals(
                List.of(
                        "Cannot use spoof.gamemode.enabled: maybe, so true applies",
                        "Cannot use spoof.entity-data.health.spoof-value: 0, so 20.0 applies"),
                warnings);
    }

    private static List<String> lines(String resource) throws IOException {
        try (InputStream stream = SettingsFileTest.class.getResourceAsStream(resource)) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .toList();
        }
    }

    private Log logger() {
        return Fakes.answering(Log.class, Map.of("warning", arguments -> warnings.add((String) arguments[0])));
    }
}
