package com.deathmotion.antihealthindicator.fabric;

import com.deathmotion.antihealthindicator.Log;
import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.logging.Log4jLog;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.nio.file.Path;
import net.fabricmc.loader.api.ModContainer;
import org.apache.logging.log4j.LogManager;
import org.jspecify.annotations.Nullable;

final class FabricPlatform implements Platform {
    private final ModContainer mod;
    private final Path folder;
    private final Log logger = new Log4jLog(LogManager.getLogger("AntiHealthIndicator"));

    FabricPlatform(ModContainer mod, Path folder) {
        this.mod = mod;
        this.folder = folder;
    }

    @Override
    public String version() {
        return mod.getMetadata().getVersion().getFriendlyString();
    }

    @Override
    public Path dataFolder() {
        return folder;
    }

    @Override
    public Log logger() {
        return logger;
    }

    // the player is a class of the game, and the loader has no permissions, so nobody bypasses or is told
    @Override
    public @Nullable Sender player(ConduitUser user) {
        return null;
    }
}
