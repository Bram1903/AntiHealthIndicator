package com.deathmotion.antihealthindicator.minestom;

import com.deathmotion.antihealthindicator.Log;
import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.logging.Slf4jLog;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Properties;
import org.jspecify.annotations.Nullable;
import org.slf4j.LoggerFactory;

final class MinestomPlatform implements Platform {
    private static final String PROPERTIES = "/antihealthindicator.properties";

    private final Path folder;
    private final String version = readVersion();
    private final Log logger = new Slf4jLog(LoggerFactory.getLogger("AntiHealthIndicator"));

    MinestomPlatform(Path folder) {
        this.folder = folder;
    }

    @Override
    public String version() {
        return version;
    }

    @Override
    public Path dataFolder() {
        return folder;
    }

    @Override
    public Log logger() {
        return logger;
    }

    // Minestom has no permissions, so nobody bypasses or is told
    @Override
    public @Nullable Sender player(ConduitUser user) {
        return null;
    }

    private static String readVersion() {
        Properties properties = new Properties();
        try (InputStream input = MinestomPlatform.class.getResourceAsStream(PROPERTIES)) {
            if (input == null) {
                throw new IOException("the jar holds no " + PROPERTIES);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return properties.getProperty("version");
    }
}
