package com.deathmotion.antihealthindicator.spoofer.entitydata;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.tracker.EntityTracker;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.AddMob;
import com.deathmotion.conduit.api.packet.play.clientbound.AddPlayer;
import com.deathmotion.conduit.api.packet.play.clientbound.SetEntityData;
import com.deathmotion.conduit.api.release.Release;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.entity.data.EntityData;
import com.deathmotion.conduit.api.world.entity.data.animal.wolf.Wolf;
import com.deathmotion.conduit.api.world.entity.data.entity.Entity;
import com.deathmotion.conduit.api.world.entity.data.living.LivingEntity;
import com.deathmotion.conduit.api.world.entity.data.living.mob.TamableAnimal;
import com.deathmotion.conduit.api.world.entity.data.living.mob.TamableAnimalFlag;
import com.deathmotion.conduit.api.world.entity.data.player.Player;
import java.util.Set;
import java.util.function.Supplier;

public final class EntityDataSpoofer implements ConduitListeners {
    // full air: with less, a client before 1.21.5 ticks it down itself and shows drowning bubbles
    private static final Integer FULL_AIR = 300;
    private static final Float NO_ABSORPTION = 0.0f;
    private static final Integer NO_SCORE = 0;

    private final Attachment<Viewer> viewers;
    private final EntityTracker entities;
    private final Supplier<Settings> settings;

    public EntityDataSpoofer(Attachment<Viewer> viewers, EntityTracker entities, Supplier<Settings> settings) {
        this.viewers = viewers;
        this.entities = entities;
        this.settings = settings;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.SET_ENTITY_DATA, Priority.LATEST, this::entityData);
        listeners.listen(viewers, Play.Clientbound.ADD_MOB, Priority.LATEST, this::addMob);
        listeners.listen(viewers, Play.Clientbound.ADD_PLAYER, Priority.LATEST, this::addPlayer);
    }

    private void entityData(SetEntityData packet, Viewer viewer, ListenContext context) {
        TrackedEntity entity = entities.entity(packet.entityId(), viewer, context.data());
        if (entity != null) {
            spoof(packet.entityData(), entity, viewer);
        }
    }

    // through 1.14.4 a spawn packet carries the whole entity data, and Conduit knows its type only after it
    private void addMob(AddMob packet, Viewer viewer, ListenContext context) {
        if (carriesEntityData(context)) {
            EntityType type = packet.entityType();
            if (type != null) {
                added(packet.entityId(), type, packet.entityData(), viewer, context);
            }
        }
    }

    private void addPlayer(AddPlayer packet, Viewer viewer, ListenContext context) {
        if (carriesEntityData(context)) {
            added(packet.entityId(), EntityType.PLAYER, packet.entityData(), viewer, context);
        }
    }

    private void added(int id, EntityType type, EntityData data, Viewer viewer, ListenContext context) {
        TrackedEntity entity = entities.added(id, type, viewer, context.data());
        if (entity != null) {
            spoof(data, entity, viewer);
        }
    }

    private static boolean carriesEntityData(ListenContext context) {
        return !context.release().isAtLeast(Release.V1_15);
    }

    private void spoof(EntityData data, TrackedEntity entity, Viewer viewer) {
        float health = data.getFloatOr(LivingEntity.HEALTH, Float.NaN);
        if (!Float.isNaN(health)) {
            entity.realHealth(health);
        }
        if (entity.isWolf()) {
            rememberTamed(data, entity);
        }

        Settings.Entities settings = this.settings.get().entities();
        if (!viewer.hidesEntityData(entity, settings)) {
            return;
        }
        if (settings.air() && data.has(Entity.AIR_SUPPLY)) {
            data.set(Entity.AIR_SUPPLY, FULL_AIR);
        }
        if (viewer.hidesHealth(entity, settings)) {
            if (health > 0) {
                data.set(LivingEntity.HEALTH, SpoofedHealth.of(entity, viewer, settings));
            }
            if (entity.isWolf() && !entity.isTamedWolf()) {
                hideWolfHealth(data, entity, viewer, settings);
            }
        }
        if (entity.isPlayer()) {
            if (settings.absorption() && data.has(Player.ABSORPTION)) {
                data.set(Player.ABSORPTION, NO_ABSORPTION);
            }
            if (settings.score() && data.has(Player.SCORE)) {
                data.set(Player.SCORE, NO_SCORE);
            }
        }
    }

    private static void rememberTamed(EntityData data, TrackedEntity entity) {
        Set<TamableAnimalFlag> flags = data.get(TamableAnimal.FLAGS);
        if (flags != null) {
            entity.tamed(flags.contains(TamableAnimalFlag.TAME));
        }
    }

    // through 1.14.4 a wolf's tail reads a health field of the wolf's own, which a tamed wolf keeps real
    private static void hideWolfHealth(
            EntityData data, TrackedEntity entity, Viewer viewer, Settings.Entities settings) {
        if (data.getFloatOr(Wolf.HEALTH, Float.NaN) > 0) {
            data.set(Wolf.HEALTH, SpoofedHealth.of(entity, viewer, settings));
        }
    }
}
