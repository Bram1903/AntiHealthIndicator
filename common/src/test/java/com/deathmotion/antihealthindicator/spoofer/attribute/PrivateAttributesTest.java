package com.deathmotion.antihealthindicator.spoofer.attribute;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.deathmotion.antihealthindicator.Fakes;
import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.release.Release;
import com.deathmotion.conduit.api.world.entity.Attribute;
import com.deathmotion.conduit.api.world.entity.EntityType;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class PrivateAttributesTest {
    private static final Settings SETTINGS = Settings.DEFAULTS;

    private final Viewer viewer = new Viewer(Fakes.user(Release.V26_4, 1, new ArrayList<>()));

    @Test
    void anotherEntityShowsItsSizeButNotItsSpeedOrMaximum() {
        TrackedEntity zombie = entity(2, EntityType.ZOMBIE);
        assertTrue(PrivateAttributes.hidden(Attribute.MOVEMENT_SPEED, zombie, viewer, SETTINGS));
        assertTrue(PrivateAttributes.hidden(Attribute.MAX_HEALTH, zombie, viewer, SETTINGS));
        assertTrue(PrivateAttributes.hidden(Attribute.MAX_ABSORPTION, zombie, viewer, SETTINGS));
        assertFalse(PrivateAttributes.hidden(Attribute.SCALE, zombie, viewer, SETTINGS));
        assertFalse(PrivateAttributes.hidden(Attribute.STEP_HEIGHT, zombie, viewer, SETTINGS));
    }

    @Test
    void theVehicleShowsEverything() {
        TrackedEntity horse = entity(2, EntityType.HORSE);
        viewer.vehicleId(2);
        assertFalse(PrivateAttributes.hidden(Attribute.MOVEMENT_SPEED, horse, viewer, SETTINGS));
        assertFalse(PrivateAttributes.hidden(Attribute.MAX_HEALTH, horse, viewer, SETTINGS));
        assertFalse(viewer.hidesHealth(horse, SETTINGS.entities()));
    }

    @Test
    void aBossShowsEverything() {
        TrackedEntity wither = entity(2, EntityType.WITHER);
        assertFalse(PrivateAttributes.hidden(Attribute.ARMOR, wither, viewer, SETTINGS));
        assertFalse(viewer.hidesHealth(wither, SETTINGS.entities()));
    }

    @Test
    void aGolemKeepsItsMaximumForItsCracks() {
        TrackedEntity golem = entity(2, EntityType.IRON_GOLEM);
        assertFalse(PrivateAttributes.hidden(Attribute.MAX_HEALTH, golem, viewer, SETTINGS));
        assertTrue(PrivateAttributes.hidden(Attribute.ARMOR, golem, viewer, SETTINGS));
        assertTrue(viewer.hidesHealth(golem, SETTINGS.entities()));
    }

    @Test
    void aTamedWolfKeepsItsHealthAndMaximumForItsTail() {
        TrackedEntity wolf = entity(2, EntityType.WOLF);
        assertTrue(viewer.hidesHealth(wolf, SETTINGS.entities()));

        wolf.tamed(true);
        assertFalse(viewer.hidesHealth(wolf, SETTINGS.entities()));
        assertFalse(PrivateAttributes.hidden(Attribute.MAX_HEALTH, wolf, viewer, SETTINGS));
    }

    @Test
    void beforeOneFifteenATamedWolfsTailReadsAFieldOfItsOwn() {
        Viewer old = new Viewer(Fakes.user(Release.V1_14_4, 1, new ArrayList<>()));
        TrackedEntity wolf = entity(2, EntityType.WOLF);
        wolf.tamed(true);
        assertTrue(old.hidesHealth(wolf, SETTINGS.entities()));
        assertFalse(PrivateAttributes.hidden(Attribute.MAX_HEALTH, wolf, old, SETTINGS));
    }

    @Test
    void aMaximumStaysRealWhereTheHealthIsShown() {
        Settings playersOnly = new Settings(
                SETTINGS.updateCheck(),
                false,
                true,
                true,
                new Settings.Entities(true, true, true, true, 20.0f, true, true, true),
                SETTINGS.items(),
                true);
        TrackedEntity zombie = entity(2, EntityType.ZOMBIE);
        assertFalse(PrivateAttributes.hidden(Attribute.MAX_HEALTH, zombie, viewer, playersOnly));
        assertTrue(PrivateAttributes.hidden(Attribute.MOVEMENT_SPEED, zombie, viewer, playersOnly));
        assertTrue(PrivateAttributes.hidden(Attribute.MAX_HEALTH, entity(3, EntityType.PLAYER), viewer, playersOnly));
    }

    @Test
    void aBypassingPlayerSeesEverything() {
        viewer.bypass();
        TrackedEntity zombie = entity(2, EntityType.ZOMBIE);
        assertFalse(PrivateAttributes.hidden(Attribute.MOVEMENT_SPEED, zombie, viewer, SETTINGS));
        assertFalse(viewer.hidesEntityData(zombie, SETTINGS.entities()));
    }

    private static TrackedEntity entity(int id, EntityType type) {
        return new TrackedEntity(id, type, 20.0f);
    }
}
