package com.deathmotion.antihealthindicator.viewer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.deathmotion.conduit.api.world.entity.EntityType;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;

class TrackedEntitiesTest {

    @Test
    void answersAsAMapDoesThroughGrowthAndRemoval() {
        TrackedEntities entities = new TrackedEntities();
        Map<Integer, TrackedEntity> expected = new HashMap<>();
        Random random = new Random(42);
        for (int step = 0; step < 200_000; step++) {
            int id = random.nextInt(2_000);
            if (random.nextInt(3) == 0) {
                entities.remove(id);
                expected.remove(id);
            } else {
                TrackedEntity entity = new TrackedEntity(id, EntityType.ZOMBIE, 20.0f);
                entities.put(entity);
                expected.put(id, entity);
            }
        }
        assertEquals(expected.size(), entities.size());
        for (int id = 0; id < 2_000; id++) {
            assertSame(expected.get(id), entities.get(id), "entity " + id);
        }
    }

    @Test
    void clearForgetsEverything() {
        TrackedEntities entities = new TrackedEntities();
        entities.put(new TrackedEntity(5, EntityType.ZOMBIE, 20.0f));
        entities.clear();
        assertEquals(0, entities.size());
        assertSame(null, entities.get(5));
    }
}
