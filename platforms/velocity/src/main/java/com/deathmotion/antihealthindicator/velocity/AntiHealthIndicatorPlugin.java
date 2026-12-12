package com.deathmotion.antihealthindicator.velocity;

import com.deathmotion.antihealthindicator.AntiHealthIndicator;
import com.deathmotion.conduit.api.velocity.ConduitVelocity;
import com.google.inject.Inject;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import java.nio.file.Path;
import org.slf4j.Logger;

public final class AntiHealthIndicatorPlugin {
    private final ProxyServer proxy;
    private final AntiHealthIndicator antiHealthIndicator;

    // Velocity makes a plugin after the plugins it depends on, so Conduit is there
    @Inject
    public AntiHealthIndicatorPlugin(
            ProxyServer proxy, Logger logger, PluginContainer container, @DataDirectory Path folder) {
        this.proxy = proxy;
        this.antiHealthIndicator = new AntiHealthIndicator(
                ConduitVelocity.register(container), new VelocityPlatform(container, folder, logger));
        antiHealthIndicator.enable();
    }

    // a command is registered with the plugin's instance, which Velocity knows only once every plugin is made
    @Subscribe
    public void onInitialize(ProxyInitializeEvent event) {
        CommandManager commands = proxy.getCommandManager();
        commands.register(
                commands.metaBuilder("antihealthindicator")
                        .aliases("ahi")
                        .plugin(this)
                        .build(),
                new VelocityCommand(antiHealthIndicator.command()));
    }
}
