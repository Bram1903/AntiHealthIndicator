package com.deathmotion.antihealthindicator.sponge;

import com.deathmotion.antihealthindicator.Log;
import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.logging.Log4jLog;
import com.deathmotion.conduit.api.sponge.ConduitSponge;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;
import org.spongepowered.api.entity.living.player.server.ServerPlayer;
import org.spongepowered.plugin.PluginContainer;

final class SpongePlatform implements Platform {
    private final PluginContainer container;
    private final Path folder;
    private final Log logger;

    SpongePlatform(PluginContainer container, Path folder) {
        this.container = container;
        this.folder = folder;
        this.logger = new Log4jLog(container.logger());
    }

    @Override
    public String version() {
        return container.metadata().version().toString();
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
        ServerPlayer player = ConduitSponge.player(user);
        return player != null ? new SpongeSender(player, player) : null;
    }
}
