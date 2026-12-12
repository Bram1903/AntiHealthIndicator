package com.deathmotion.antihealthindicator.tracker;

import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.Respawn;
import com.deathmotion.conduit.api.packet.play.clientbound.SetEntityLink;
import com.deathmotion.conduit.api.packet.play.clientbound.SetPassengers;
import com.deathmotion.conduit.api.release.GameData;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.level.respawn.RespawnOutcome;

public final class VehicleTracker implements ConduitListeners {
    private final Attachment<Viewer> viewers;
    private final VehicleReveal reveal;

    public VehicleTracker(Attachment<Viewer> viewers, VehicleReveal reveal) {
        this.viewers = viewers;
        this.reveal = reveal;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.SET_PASSENGERS, Priority.LATEST, this::passengers);
        listeners.listen(viewers, Play.Clientbound.SET_ENTITY_LINK, Priority.LATEST, this::link);
        listeners.listen(viewers, Play.Clientbound.RESPAWN, Priority.LATEST, this::respawn);
    }

    // the client seats exactly the passengers listed, so a list without the viewer is a dismount
    private void passengers(SetPassengers packet, Viewer viewer, ListenContext context) {
        int vehicle = packet.vehicle();
        if (packet.passengers().contains(viewer.user().entityId())) {
            mount(vehicle, viewer, context.data());
        } else if (vehicle == viewer.vehicleId()) {
            dismount(viewer, context.data());
        }
    }

    // before 1.9 a link that is no lead seats its source on its destination, and from 1.9 every link is a lead
    private void link(SetEntityLink packet, Viewer viewer, ListenContext context) {
        if (packet.leash() || packet.sourceId() != viewer.user().entityId()) {
            return;
        }
        if (packet.destinationId() < 0) {
            dismount(viewer, context.data());
        } else {
            mount(packet.destinationId(), viewer, context.data());
        }
    }

    // the new player rides nothing, and where the client keeps its level it keeps the old vehicle as well
    private void respawn(Respawn packet, Viewer viewer, ListenContext context) {
        RespawnOutcome outcome = context.respawnOutcome();
        if (outcome != null && !outcome.replacesLevel()) {
            dismount(viewer, context.data());
        }
    }

    private void mount(int vehicle, Viewer viewer, GameData data) {
        if (vehicle == viewer.vehicleId()) {
            return;
        }
        dismount(viewer, data);
        viewer.vehicleId(vehicle);
        TrackedEntity entity = viewer.entities().get(vehicle);
        if (entity != null) {
            reveal.mounted(entity, viewer, data);
        }
    }

    private void dismount(Viewer viewer, GameData data) {
        int vehicle = viewer.vehicleId();
        if (vehicle == Viewer.NO_VEHICLE) {
            return;
        }
        viewer.vehicleId(Viewer.NO_VEHICLE);
        TrackedEntity entity = viewer.entities().get(vehicle);
        if (entity != null) {
            reveal.left(entity, viewer, data);
        }
    }
}
