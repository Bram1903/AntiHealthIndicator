package com.deathmotion.antihealthindicator.spoofer.entitydata;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.spoofer.Crackiness;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import java.util.concurrent.ThreadLocalRandom;

public final class SpoofedHealth {
    private static final float LEAST = 1.0f;

    private SpoofedHealth() {}

    public static float of(TrackedEntity entity, Viewer viewer, Settings.Entities settings) {
        float maxHealth = entity.shownMaxHealth();
        if (entity.isIronGolem() && viewer.golemCracksShown() && maxHealth > 0) {
            return Crackiness.GOLEM.healthWithSameCracks(entity.realHealth(), maxHealth);
        }
        // a health above the maximum the client holds is one no entity can have
        float most = maxHealth < settings.healthValue() ? Math.max(LEAST, maxHealth) : settings.healthValue();
        if (!settings.randomHealth()) {
            return most;
        }
        return LEAST + ThreadLocalRandom.current().nextFloat() * (most - LEAST);
    }
}
