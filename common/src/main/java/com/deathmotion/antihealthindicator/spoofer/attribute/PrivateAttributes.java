package com.deathmotion.antihealthindicator.spoofer.attribute;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.release.GameData;
import com.deathmotion.conduit.api.world.entity.Attribute;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.entity.attribute.AttributeRange;
import java.util.Set;

public final class PrivateAttributes {
    // what effects, enchantments and the server's own values change; size, name tags and physics stay real
    private static final Set<Attribute> PRIVATE = Set.of(
            Attribute.MAX_HEALTH,
            Attribute.MAX_ABSORPTION,
            Attribute.ARMOR,
            Attribute.ARMOR_TOUGHNESS,
            Attribute.LUCK,
            Attribute.MOVEMENT_SPEED,
            Attribute.JUMP_STRENGTH,
            Attribute.SAFE_FALL_DISTANCE,
            Attribute.ATTACK_SPEED,
            Attribute.MINING_EFFICIENCY,
            Attribute.OXYGEN_BONUS,
            Attribute.SUBMERGED_MINING_SPEED,
            Attribute.WATER_MOVEMENT_EFFICIENCY,
            Attribute.MOVEMENT_EFFICIENCY,
            Attribute.SNEAKING_SPEED,
            Attribute.SWEEPING_DAMAGE_RATIO,
            Attribute.BURNING_TIME,
            Attribute.EXPLOSION_KNOCKBACK_RESISTANCE);

    private PrivateAttributes() {}

    public static boolean hidden(Attribute attribute, TrackedEntity entity, Viewer viewer, Settings settings) {
        if (!settings.attributes() || viewer.showsAsSent(entity) || !PRIVATE.contains(attribute)) {
            return false;
        }
        return !attribute.equals(Attribute.MAX_HEALTH) || maxHealthHidden(entity, viewer, settings);
    }

    public static double hiddenValue(EntityType type, Attribute attribute, GameData data) {
        Double typeDefault = data.defaultAttributes().value(type, attribute);
        if (typeDefault != null) {
            return typeDefault;
        }
        AttributeRange range = data.attributeRanges().range(attribute);
        return range != null ? range.defaultValue() : Double.NaN;
    }

    private static boolean maxHealthHidden(TrackedEntity entity, Viewer viewer, Settings settings) {
        // the client draws a golem's cracks and a tamed wolf's tail from the health against the maximum
        return viewer.hidesHealth(entity, settings.entities()) && !entity.isIronGolem() && !entity.isTamedWolf();
    }
}
