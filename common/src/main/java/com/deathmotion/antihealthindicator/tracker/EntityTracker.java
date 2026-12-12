package com.deathmotion.antihealthindicator.tracker;

import com.deathmotion.antihealthindicator.spoofer.attribute.PrivateAttributes;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.collection.IntList;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.Login;
import com.deathmotion.conduit.api.packet.play.clientbound.RemoveEntities;
import com.deathmotion.conduit.api.packet.play.clientbound.RemoveEntity;
import com.deathmotion.conduit.api.packet.play.clientbound.Respawn;
import com.deathmotion.conduit.api.packet.play.clientbound.StartConfiguration;
import com.deathmotion.conduit.api.release.GameData;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.entity.Attribute;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.level.respawn.RespawnOutcome;
import org.jspecify.annotations.Nullable;

public final class EntityTracker implements ConduitListeners {
    private final Attachment<Viewer> viewers;

    public EntityTracker(Attachment<Viewer> viewers) {
        this.viewers = viewers;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.REMOVE_ENTITIES, Priority.LATEST, this::removeEntities);
        listeners.listen(viewers, Play.Clientbound.REMOVE_ENTITY, Priority.LATEST, this::removeEntity);
        listeners.listen(viewers, Play.Clientbound.RESPAWN, Priority.LATEST, this::respawn);
        listeners.listen(viewers, Play.Clientbound.LOGIN, Priority.LATEST, this::login);
        listeners.listen(viewers, Play.Clientbound.START_CONFIGURATION, Priority.LATEST, this::configuration);
    }

    public @Nullable TrackedEntity entity(int id, Viewer viewer, GameData data) {
        TrackedEntity known = viewer.entities().get(id);
        // the player sees its own entity as sent
        if (known != null || id == viewer.user().entityId()) {
            return known;
        }
        EntityType type = viewer.user().entityType(id);
        return type != null ? added(id, type, viewer, data) : null;
    }

    // only a living entity has health and attributes, and an id the server gives again names a new entity
    public @Nullable TrackedEntity added(int id, EntityType type, Viewer viewer, GameData data) {
        viewer.forgetEntity(id);
        if (!data.defaultAttributes().hasAttributes(type)) {
            return null;
        }
        float maxHealth = (float) PrivateAttributes.hiddenValue(type, Attribute.MAX_HEALTH, data);
        TrackedEntity entity = new TrackedEntity(id, type, maxHealth);
        viewer.entities().put(entity);
        return entity;
    }

    private void removeEntities(RemoveEntities packet, Viewer viewer, ListenContext context) {
        IntList ids = packet.entityIds();
        for (int i = 0; i < ids.size(); i++) {
            viewer.forgetEntity(ids.get(i));
        }
    }

    private void removeEntity(RemoveEntity packet, Viewer viewer, ListenContext context) {
        viewer.forgetEntity(packet.entityId());
    }

    private void respawn(Respawn packet, Viewer viewer, ListenContext context) {
        RespawnOutcome outcome = context.respawnOutcome();
        if (outcome == null || outcome.replacesLevel()) {
            viewer.forgetEntities();
        }
    }

    private void login(Login packet, Viewer viewer, ListenContext context) {
        viewer.forgetEntities();
    }

    private void configuration(StartConfiguration packet, Viewer viewer, ListenContext context) {
        viewer.forgetEntities();
    }
}
