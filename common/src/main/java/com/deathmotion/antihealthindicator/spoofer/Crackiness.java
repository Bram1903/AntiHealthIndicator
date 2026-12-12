package com.deathmotion.antihealthindicator.spoofer;

public final class Crackiness {
    public static final Crackiness GOLEM = new Crackiness(0.75f, 0.5f, 0.25f);
    public static final Crackiness WOLF_ARMOR = new Crackiness(0.95f, 0.69f, 0.32f);

    private static final float BELOW_BOUND = 0.01f;
    private static final int NONE = 0;
    private static final int LOW = 1;
    private static final int MEDIUM = 2;
    private static final int HIGH = 3;

    private final float fractionLow;
    private final float fractionMedium;
    private final float fractionHigh;

    private Crackiness(float fractionLow, float fractionMedium, float fractionHigh) {
        this.fractionLow = fractionLow;
        this.fractionMedium = fractionMedium;
        this.fractionHigh = fractionHigh;
    }

    public int level(float fraction) {
        if (fraction < fractionHigh) {
            return HIGH;
        }
        if (fraction < fractionMedium) {
            return MEDIUM;
        }
        return fraction < fractionLow ? LOW : NONE;
    }

    public float healthWithSameCracks(float health, float maxHealth) {
        return switch (level(health / maxHealth)) {
            case NONE -> maxHealth;
            case LOW -> maxHealth * (fractionLow - BELOW_BOUND);
            case MEDIUM -> maxHealth * (fractionMedium - BELOW_BOUND);
            default -> maxHealth * (fractionHigh - BELOW_BOUND);
        };
    }

    public int damageWithSameCracks(int damage, int maxDamage) {
        int level = levelByDamage(damage, maxDamage);
        int least = 0;
        while (levelByDamage(least, maxDamage) != level) {
            least++;
        }
        return least;
    }

    private int levelByDamage(int damage, int maxDamage) {
        return level((float) (maxDamage - damage) / maxDamage);
    }
}
