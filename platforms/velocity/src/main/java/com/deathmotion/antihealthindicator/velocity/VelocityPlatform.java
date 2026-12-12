package com.deathmotion.antihealthindicator.velocity;

import com.deathmotion.antihealthindicator.Log;
import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.logging.Slf4jLog;
import com.deathmotion.conduit.api.user.ConduitUser;
import com.deathmotion.conduit.api.velocity.ConduitVelocity;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.Player;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

final class VelocityPlatform implements Platform {
    private final PluginContainer container;
    private final Path folder;
    private final Log logger;

    VelocityPlatform(PluginContainer container, Path folder, Logger logger) {
        this.container = container;
        this.folder = folder;
        this.logger = new Slf4jLog(logger);
    }

    @Override
    public String version() {
        return container.getDescription().getVersion().orElseThrow();
    }

    @Override
    public Path dataFolder() {
        return folder;
    }

    @Override
    public Log logger() {
        return logger;
    }

    @Override
    public @Nullable Sender player(ConduitUser user) {
        Player player = ConduitVelocity.player(user);
        return player != null ? new VelocitySender(player) : null;
    }
}
