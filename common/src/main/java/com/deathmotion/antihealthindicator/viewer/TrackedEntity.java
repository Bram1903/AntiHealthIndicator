package com.deathmotion.antihealthindicator.viewer;

import com.deathmotion.conduit.api.packet.play.clientbound.UpdateAttributes.AttributeSnapshot;
import com.deathmotion.conduit.api.world.entity.Attribute;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.entity.attribute.AttributeRanges;
import java.util.ArrayList;
import java.util.List;

public final class TrackedEntity {
    private final int id;
    private final boolean player;
    private final boolean boss;
    private final boolean ironGolem;
    private final boolean wolf;
    private final List<AttributeSnapshot> realAttributes = new ArrayList<>();
    private float realHealth = Float.NaN;
    private float shownMaxHealth;
    private boolean tamed;

    public TrackedEntity(int id, EntityType type, float defaultMaxHealth) {
        this.id = id;
        this.player = type.equals(EntityType.PLAYER);
        this.boss = type.equals(EntityType.WITHER) || type.equals(EntityType.ENDER_DRAGON);
        this.ironGolem = type.equals(EntityType.IRON_GOLEM);
        this.wolf = type.equals(EntityType.WOLF);
        this.shownMaxHealth = defaultMaxHealth;
    }

    public int id() {
        return id;
    }

    public boolean isPlayer() {
        return player;
    }

    public boolean isBoss() {
        return boss;
    }

    public boolean isIronGolem() {
        return ironGolem;
    }

    public boolean isWolf() {
        return wolf;
    }

    public boolean isTamedWolf() {
        return wolf && tamed;
    }

    public void tamed(boolean tamed) {
        this.tamed = tamed;
    }

    public boolean realHealthKnown() {
        return !Float.isNaN(realHealth);
    }

    public float realHealth() {
        return realHealth;
    }

    public void realHealth(float health) {
        this.realHealth = health;
    }

    public float shownMaxHealth() {
        return shownMaxHealth;
    }

    public void shownMaxHealth(float maxHealth) {
        this.shownMaxHealth = maxHealth;
    }

    public void shown(AttributeSnapshot snapshot, AttributeRanges ranges) {
        if (snapshot.attribute().equals(Attribute.MAX_HEALTH)) {
            Double maxHealth = ranges.value(snapshot);
            if (maxHealth != null) {
                shownMaxHealth = maxHealth.floatValue();
            }
        }
    }

    public List<AttributeSnapshot> realAttributes() {
        return realAttributes;
    }

    public void rememberReal(AttributeSnapshot snapshot) {
        for (int i = 0; i < realAttributes.size(); i++) {
            if (realAttributes.get(i).attribute().equals(snapshot.attribute())) {
                realAttributes.set(i, snapshot);
                return;
            }
        }
        realAttributes.add(snapshot);
    }
}
