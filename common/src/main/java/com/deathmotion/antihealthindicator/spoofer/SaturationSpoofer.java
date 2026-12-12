package com.deathmotion.antihealthindicator.spoofer;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.SetHealth;
import com.deathmotion.conduit.api.user.Attachment;
import java.util.function.Supplier;

public final class SaturationSpoofer implements ConduitListeners {
    private final Attachment<Viewer> viewers;
    private final Supplier<Settings> settings;

    public SaturationSpoofer(Attachment<Viewer> viewers, Supplier<Settings> settings) {
        this.viewers = viewers;
        this.settings = settings;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.SET_HEALTH, Priority.LATEST, this::health);
    }

    private void health(SetHealth packet, Viewer viewer, ListenContext context) {
        // the food bar shakes only at a saturation of 0 or less, which NaN never is
        if (!viewer.bypassed() && settings.get().saturation() && packet.saturation() > 0) {
            packet.saturation(Float.NaN);
        }
    }
}
