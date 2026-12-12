package com.deathmotion.antihealthindicator.bukkit;

import com.deathmotion.antihealthindicator.AntiHealthIndicator;
import com.deathmotion.conduit.api.paper.ConduitPaper;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class AntiHealthIndicatorPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        AntiHealthIndicator antiHealthIndicator =
                new AntiHealthIndicator(ConduitPaper.register(this), new BukkitPlatform(this));
        antiHealthIndicator.enable();

        PluginCommand command = getCommand("antihealthindicator");
        if (command != null) {
            BukkitCommand executor = new BukkitCommand(antiHealthIndicator.command());
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }
}
