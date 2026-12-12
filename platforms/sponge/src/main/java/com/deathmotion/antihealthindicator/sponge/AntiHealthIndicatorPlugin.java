package com.deathmotion.antihealthindicator.sponge;

import com.deathmotion.antihealthindicator.AntiHealthIndicator;
import com.deathmotion.conduit.api.sponge.ConduitSponge;
import com.google.inject.Inject;
import java.nio.file.Path;
import org.spongepowered.api.command.Command;
import org.spongepowered.api.config.ConfigDir;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.lifecycle.RegisterCommandEvent;
import org.spongepowered.plugin.PluginContainer;

public final class AntiHealthIndicatorPlugin {
    private final PluginContainer container;
    private final AntiHealthIndicator antiHealthIndicator;

    // Sponge makes a plugin after the plugins it depends on, so Conduit is there
    @Inject
    public AntiHealthIndicatorPlugin(PluginContainer container, @ConfigDir(sharedRoot = false) Path folder) {
        this.container = container;
        this.antiHealthIndicator =
                new AntiHealthIndicator(ConduitSponge.register(container), new SpongePlatform(container, folder));
        antiHealthIndicator.enable();
    }

    @Listener
    public void onRegisterCommands(RegisterCommandEvent<Command.Raw> event) {
        event.register(container, new SpongeCommand(antiHealthIndicator.command()), "antihealthindicator", "ahi");
    }
}
