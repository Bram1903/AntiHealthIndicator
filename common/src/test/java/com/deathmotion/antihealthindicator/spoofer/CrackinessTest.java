package com.deathmotion.antihealthindicator.spoofer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CrackinessTest {

    @Test
    void aGolemShowsTheSameCracksAtTheTopOfItsBand() {
        assertEquals(100.0f, Crackiness.GOLEM.healthWithSameCracks(80.0f, 100.0f));
        assertEquals(74.0f, Crackiness.GOLEM.healthWithSameCracks(51.0f, 100.0f), 0.001f);
        assertEquals(49.0f, Crackiness.GOLEM.healthWithSameCracks(25.0f, 100.0f), 0.001f);
        assertEquals(24.0f, Crackiness.GOLEM.healthWithSameCracks(3.0f, 100.0f), 0.001f);
    }

    @Test
    void aGolemKeepsItsBandWhateverItsMaximum() {
        float[] maxima = {1.0f, 7.0f, 37.5f, 100.0f, 1024.0f};
        for (float maxHealth : maxima) {
            for (float health = 0.5f; health <= maxHealth; health += maxHealth / 40) {
                float spoofed = Crackiness.GOLEM.healthWithSameCracks(health, maxHealth);
                assertEquals(
                        Crackiness.GOLEM.level(health / maxHealth),
                        Crackiness.GOLEM.level(spoofed / maxHealth),
                        health + " of " + maxHealth);
            }
        }
    }

    @Test
    void wolfArmorShowsTheLeastDamageOfTheSameCracks() {
        int maxDamage = 64;
        assertEquals(0, Crackiness.WOLF_ARMOR.damageWithSameCracks(3, maxDamage));
        assertEquals(4, Crackiness.WOLF_ARMOR.damageWithSameCracks(19, maxDamage));
        assertEquals(20, Crackiness.WOLF_ARMOR.damageWithSameCracks(40, maxDamage));
        assertEquals(44, Crackiness.WOLF_ARMOR.damageWithSameCracks(63, maxDamage));
    }

    @Test
    void wolfArmorKeepsItsBandWhateverItsDurability() {
        for (int maxDamage = 1; maxDamage <= 200; maxDamage++) {
            for (int damage = 0; damage <= maxDamage; damage++) {
                int spoofed = Crackiness.WOLF_ARMOR.damageWithSameCracks(damage, maxDamage);
                assertEquals(level(damage, maxDamage), level(spoofed, maxDamage), damage + " of " + maxDamage);
            }
        }
    }

    private static int level(int damage, int maxDamage) {
        return Crackiness.WOLF_ARMOR.level((float) (maxDamage - damage) / maxDamage);
    }
}
