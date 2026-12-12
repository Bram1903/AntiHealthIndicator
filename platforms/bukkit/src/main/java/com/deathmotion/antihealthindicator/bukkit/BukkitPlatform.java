package com.deathmotion.antihealthindicator.bukkit;

import com.deathmotion.antihealthindicator.Log;
import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.logging.JavaLog;
import com.deathmotion.conduit.api.paper.ConduitPaper;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.nio.file.Path;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.Nullable;

final class BukkitPlatform implements Platform {
    private final JavaPlugin plugin;
    private final Log logger;

    BukkitPlatform(JavaPlugin plugin) {
        this.plugin = plugin;
        this.logger = new JavaLog(plugin.getLogger());
    }

    // the plugin's description is read the same way on every release from 1.8.8
    @Override
    @SuppressWarnings("deprecation")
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
        Player player = ConduitPaper.player(user);
        return player != null ? new BukkitSender(player) : null;
    }
}
