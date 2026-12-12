package com.deathmotion.antihealthindicator.neoforge;

import com.deathmotion.antihealthindicator.Log;
import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.logging.Log4jLog;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.nio.file.Path;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.jspecify.annotations.Nullable;

final class NeoForgePlatform implements Platform {
    private final ModContainer mod;
    private final Log logger = new Log4jLog(LogManager.getLogger("AntiHealthIndicator"));

    NeoForgePlatform(ModContainer mod) {
        this.mod = mod;
    }

    @Override
    public String version() {
        return mod.getModInfo().getVersion().toString();
    }

    @Override
    public Path dataFolder() {
        return FMLPaths.CONFIGDIR.get().resolve(mod.getModId());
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
