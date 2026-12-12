package com.deathmotion.antihealthindicator;

import com.deathmotion.antihealthindicator.command.AntiHealthIndicatorCommand;
import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.settings.SettingsFile;
import com.deathmotion.antihealthindicator.spoofer.GameModeSpoofer;
import com.deathmotion.antihealthindicator.spoofer.SaturationSpoofer;
import com.deathmotion.antihealthindicator.spoofer.ScoreboardSpoofer;
import com.deathmotion.antihealthindicator.spoofer.attribute.AttributeSpoofer;
import com.deathmotion.antihealthindicator.spoofer.entitydata.EntityDataSpoofer;
import com.deathmotion.antihealthindicator.spoofer.equipment.EquipmentSpoofer;
import com.deathmotion.antihealthindicator.tracker.EntityTracker;
import com.deathmotion.antihealthindicator.tracker.VehicleReveal;
import com.deathmotion.antihealthindicator.tracker.VehicleTracker;
import com.deathmotion.antihealthindicator.update.UpdateChecker;
import com.deathmotion.antihealthindicator.viewer.Bypass;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.Conduit;
import com.deathmotion.conduit.api.ConduitPlugin;
import com.deathmotion.conduit.api.event.user.UserEvent;
import com.deathmotion.conduit.api.user.Attachment;
import java.util.function.Supplier;

public final class AntiHealthIndicator {
    private final ConduitPlugin conduit;
    private final Platform platform;
    private final SettingsFile settingsFile;
    private final Bypass bypass;
    private final UpdateChecker updateChecker;
    private final AntiHealthIndicatorCommand command;
    private volatile Settings settings;

    public AntiHealthIndicator(ConduitPlugin conduit, Platform platform) {
        this.conduit = conduit;
        this.platform = platform;
        this.settingsFile = new SettingsFile(platform.dataFolder(), platform.logger());
        this.settings = settingsFile.load();
        this.bypass = new Bypass(platform);
        this.updateChecker = new UpdateChecker(platform, this::settings);
        this.command = new AntiHealthIndicatorCommand(platform.version(), this::reload);
    }

    public void enable() {
        Supplier<Settings> settings = this::settings;
        Attachment<Viewer> viewers = conduit.attach(Viewer::new);
        conduit.events().listen(viewers, UserEvent.PLAYER_AVAILABLE, (viewer, context) -> bypass.check(viewer));

        // each listener runs last, so a packet another plugin cancels is never tracked, and what it changes is hidden
        EntityTracker entities = new EntityTracker(viewers);
        conduit.events().register(entities);
        conduit.events().register(new VehicleTracker(viewers, new VehicleReveal(conduit, settings)));
        conduit.events().register(new EntityDataSpoofer(viewers, entities, settings));
        conduit.events().register(new AttributeSpoofer(viewers, entities, settings));
        conduit.events().register(new EquipmentSpoofer(viewers, settings));
        conduit.events().register(new GameModeSpoofer(viewers, settings));
        conduit.events().register(new ScoreboardSpoofer(viewers, settings));
        conduit.events().register(new SaturationSpoofer(viewers, settings));
        conduit.events().register(updateChecker);

        platform.logger().info("Enabled on Conduit " + Conduit.version());
        if (settings().updateCheck().enabled()) {
            updateChecker.check();
        }
    }

    public Settings settings() {
        return settings;
    }

    public void reload() {
        settings = settingsFile.load();
    }

    public AntiHealthIndicatorCommand command() {
        return command;
    }
}
