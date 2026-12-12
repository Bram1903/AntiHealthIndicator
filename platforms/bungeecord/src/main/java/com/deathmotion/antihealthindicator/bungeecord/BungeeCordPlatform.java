package com.deathmotion.antihealthindicator.bungeecord;

import com.deathmotion.antihealthindicator.Log;
import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.logging.JavaLog;
import com.deathmotion.conduit.api.bungeecord.ConduitBungeeCord;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.nio.file.Path;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;
import org.jspecify.annotations.Nullable;

final class BungeeCordPlatform implements Platform {
    private final Plugin plugin;
    private final Log logger;

    BungeeCordPlatform(Plugin plugin) {
        this.plugin = plugin;
        this.logger = new JavaLog(plugin.getLogger());
    }

    @Override
    public String version() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public Path dataFolder() {
        return plugin.getDataFolder().toPath();
    }

    @Override
    public Log logger() {
        return logger;
    }

    @Override
    public @Nullable Sender player(ConduitUser user) {
        ProxiedPlayer player = ConduitBungeeCord.player(user);
        return player != null ? new BungeeCordSender(player) : null;
    }
}
