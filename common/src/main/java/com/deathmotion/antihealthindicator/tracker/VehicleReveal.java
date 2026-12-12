package com.deathmotion.antihealthindicator.tracker;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.spoofer.attribute.PrivateAttributes;
import com.deathmotion.antihealthindicator.spoofer.entitydata.SpoofedHealth;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.ConduitPlugin;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.SetEntityData;
import com.deathmotion.conduit.api.packet.play.clientbound.UpdateAttributes;
import com.deathmotion.conduit.api.packet.play.clientbound.UpdateAttributes.AttributeSnapshot;
import com.deathmotion.conduit.api.release.GameData;
import com.deathmotion.conduit.api.world.entity.Attribute;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.entity.data.living.LivingEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

// the client draws the hearts, the speed and the jump of what it rides from the vehicle's own values
public final class VehicleReveal {
    private final ConduitPlugin conduit;
    private final Supplier<Settings> settings;

    public VehicleReveal(ConduitPlugin conduit, Supplier<Settings> settings) {
        this.conduit = conduit;
        this.settings = settings;
    }

    public void mounted(TrackedEntity vehicle, Viewer viewer, GameData data) {
        if (viewer.bypassed()) {
            return;
        }
        Settings settings = this.settings.get();
        List<AttributeSnapshot> real = vehicle.realAttributes();
        if (settings.attributes() && !real.isEmpty()) {
            sendAttributes(vehicle, List.copyOf(real), viewer);
            for (int i = 0; i < real.size(); i++) {
                vehicle.shown(real.get(i), data.attributeRanges());
            }
        }
        EntityType type = viewer.user().entityType(vehicle.id());
        boolean healthHidden =
                settings.entities().enabled() && settings.entities().health();
        if (type != null && healthHidden && vehicle.realHealthKnown()) {
            sendHealth(vehicle, type, vehicle.realHealth(), viewer);
        }
    }

    public void left(TrackedEntity vehicle, Viewer viewer, GameData data) {
        EntityType type = viewer.user().entityType(vehicle.id());
        if (type == null) {
            return;
        }
        Settings settings = this.settings.get();
        List<AttributeSnapshot> defaults = new ArrayList<>();
        for (AttributeSnapshot real : vehicle.realAttributes()) {
            Attribute attribute = real.attribute();
            if (!PrivateAttributes.hidden(attribute, vehicle, viewer, settings)) {
                continue;
            }
            double value = PrivateAttributes.hiddenValue(type, attribute, data);
            if (!Double.isNaN(value)) {
                AttributeSnapshot hidden = AttributeSnapshot.of(attribute, value);
                defaults.add(hidden);
                vehicle.shown(hidden, data.attributeRanges());
            }
        }
        if (!defaults.isEmpty()) {
            sendAttributes(vehicle, defaults, viewer);
        }
        if (viewer.hidesHealth(vehicle, settings.entities()) && vehicle.realHealth() > 0) {
            sendHealth(vehicle, type, SpoofedHealth.of(vehicle, viewer, settings.entities()), viewer);
        }
    }

    private void sendAttributes(TrackedEntity vehicle, List<AttributeSnapshot> attributes, Viewer viewer) {
        UpdateAttributes packet = conduit.packet(Play.Clientbound.UPDATE_ATTRIBUTES);
        packet.entityId(vehicle.id());
        packet.attributes(attributes);
        viewer.user().send(packet);
    }

    // a packet a plugin made carries no type of its own
    private void sendHealth(TrackedEntity vehicle, EntityType type, float health, Viewer viewer) {
        SetEntityData packet = conduit.packet(Play.Clientbound.SET_ENTITY_DATA);
        packet.entityId(vehicle.id());
        packet.entityData(type).set(LivingEntity.HEALTH, health);
        viewer.user().send(packet);
    }
}
