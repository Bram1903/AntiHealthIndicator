package com.deathmotion.antihealthindicator.spoofer.attribute;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.tracker.EntityTracker;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.UpdateAttributes;
import com.deathmotion.conduit.api.packet.play.clientbound.UpdateAttributes.AttributeSnapshot;
import com.deathmotion.conduit.api.user.Attachment;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class AttributeSpoofer implements ConduitListeners {
    private final Attachment<Viewer> viewers;
    private final EntityTracker entities;
    private final Supplier<Settings> settings;

    public AttributeSpoofer(Attachment<Viewer> viewers, EntityTracker entities, Supplier<Settings> settings) {
        this.viewers = viewers;
        this.entities = entities;
        this.settings = settings;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.UPDATE_ATTRIBUTES, Priority.LATEST, this::attributes);
    }

    // a hidden attribute is left out, so the client keeps the default it made the entity with
    private void attributes(UpdateAttributes packet, Viewer viewer, ListenContext context) {
        TrackedEntity entity = entities.entity(packet.entityId(), viewer, context.data());
        if (entity == null) {
            return;
        }
        Settings settings = this.settings.get();
        List<AttributeSnapshot> sent = packet.attributes();
        int hidden = 0;
        for (int i = 0; i < sent.size(); i++) {
            AttributeSnapshot snapshot = sent.get(i);
            entity.rememberReal(snapshot);
            if (PrivateAttributes.hidden(snapshot.attribute(), entity, viewer, settings)) {
                hidden++;
            } else {
                entity.shown(snapshot, context.data().attributeRanges());
            }
        }

        if (hidden == 0) {
            return;
        }
        if (hidden == sent.size()) {
            context.cancel();
            return;
        }
        List<AttributeSnapshot> shown = new ArrayList<>(sent.size() - hidden);
        for (int i = 0; i < sent.size(); i++) {
            AttributeSnapshot snapshot = sent.get(i);
            if (!PrivateAttributes.hidden(snapshot.attribute(), entity, viewer, settings)) {
                shown.add(snapshot);
            }
        }
        packet.attributes(shown);
    }
}
