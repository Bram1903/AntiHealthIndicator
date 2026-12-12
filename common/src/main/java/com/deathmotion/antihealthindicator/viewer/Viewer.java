package com.deathmotion.antihealthindicator.viewer;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.conduit.api.release.Protocol;
import com.deathmotion.conduit.api.release.Release;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.util.HashSet;
import java.util.Set;

public final class Viewer {
    public static final int NO_VEHICLE = -1;

    private final ConduitUser user;
    private final TrackedEntities entities = new TrackedEntities();
    private final Set<String> heartsObjectives = new HashSet<>();
    private final boolean golemCracksShown;
    private final boolean tamedWolfTailReadsHealth;
    private int vehicleId = NO_VEHICLE;
    private boolean bypassed;

    public Viewer(ConduitUser user) {
        this.user = user;
        Protocol client = user.protocol();
        this.golemCracksShown = client.isAtLeast(Release.V1_15);
        this.tamedWolfTailReadsHealth = client.isAtLeast(Release.V1_15);
    }

    public ConduitUser user() {
        return user;
    }

    public TrackedEntities entities() {
        return entities;
    }

    public Set<String> heartsObjectives() {
        return heartsObjectives;
    }

    public boolean bypassed() {
        return bypassed;
    }

    public void bypass() {
        bypassed = true;
    }

    public int vehicleId() {
        return vehicleId;
    }

    public void vehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public void forgetEntity(int id) {
        entities.remove(id);
        if (id == vehicleId) {
            vehicleId = NO_VEHICLE;
        }
    }

    public void forgetEntities() {
        entities.clear();
        vehicleId = NO_VEHICLE;
    }

    public boolean golemCracksShown() {
        return golemCracksShown;
    }

    public boolean showsAsSent(TrackedEntity entity) {
        // the client draws a vehicle's hearts from its health, and on 1.8 a boss bar from the boss's health
        return bypassed || entity.id() == vehicleId || entity.isBoss();
    }

    public boolean hidesEntityData(TrackedEntity entity, Settings.Entities settings) {
        return settings.enabled() && !showsAsSent(entity) && (entity.isPlayer() || !settings.playersOnly());
    }

    public boolean hidesHealth(TrackedEntity entity, Settings.Entities settings) {
        boolean tailShowsHealth = entity.isTamedWolf() && tamedWolfTailReadsHealth;
        return settings.health() && hidesEntityData(entity, settings) && !tailShowsHealth;
    }
}
