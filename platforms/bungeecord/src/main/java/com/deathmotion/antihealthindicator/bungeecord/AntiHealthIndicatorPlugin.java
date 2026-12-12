package com.deathmotion.antihealthindicator.bungeecord;

import com.deathmotion.antihealthindicator.AntiHealthIndicator;
import com.deathmotion.conduit.api.bungeecord.ConduitBungeeCord;
import net.md_5.bungee.api.plugin.Plugin;

public final class AntiHealthIndicatorPlugin extends Plugin {

    @Override
    public void onEnable() {
        AntiHealthIndicator antiHealthIndicator =
                new AntiHealthIndicator(ConduitBungeeCord.register(this), new BungeeCordPlatform(this));
        antiHealthIndicator.enable();
        getProxy().getPluginManager().registerCommand(this, new BungeeCordCommand(antiHealthIndicator.command()));
    }
}
