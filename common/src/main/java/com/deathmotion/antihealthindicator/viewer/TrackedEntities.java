package com.deathmotion.antihealthindicator.viewer;

import java.util.Arrays;
import org.jspecify.annotations.Nullable;

public final class TrackedEntities {
    private static final int FIRST_CAPACITY = 64;

    private int[] ids = new int[FIRST_CAPACITY];
    private @Nullable TrackedEntity[] entities = new TrackedEntity[FIRST_CAPACITY];
    private int size;

    public @Nullable TrackedEntity get(int id) {
        int mask = entities.length - 1;
        for (int slot = slotOf(id, mask); entities[slot] != null; slot = (slot + 1) & mask) {
            if (ids[slot] == id) {
                return entities[slot];
            }
        }
        return null;
    }

    public void put(TrackedEntity entity) {
        if ((size + 1) * 4 > entities.length * 3) {
            grow();
        }
        int mask = entities.length - 1;
        int slot = slotOf(entity.id(), mask);
        while (entities[slot] != null) {
            if (ids[slot] == entity.id()) {
                entities[slot] = entity;
                return;
            }
            slot = (slot + 1) & mask;
        }
        ids[slot] = entity.id();
        entities[slot] = entity;
        size++;
    }

    public void remove(int id) {
        int mask = entities.length - 1;
        for (int slot = slotOf(id, mask); entities[slot] != null; slot = (slot + 1) & mask) {
            if (ids[slot] == id) {
                closeGap(slot, mask);
                size--;
                return;
            }
        }
    }

    public void clear() {
        Arrays.fill(entities, null);
        size = 0;
    }

    public int size() {
        return size;
    }

    // no tombstones: a later entry of the run moves into the gap unless that puts it before its own slot
    private void closeGap(int gap, int mask) {
        int slot = (gap + 1) & mask;
        while (entities[slot] != null) {
            int home = slotOf(ids[slot], mask);
            if (((slot - home) & mask) >= ((slot - gap) & mask)) {
                ids[gap] = ids[slot];
                entities[gap] = entities[slot];
                gap = slot;
            }
            slot = (slot + 1) & mask;
        }
        entities[gap] = null;
    }

    private void grow() {
        int[] oldIds = ids;
        TrackedEntity[] oldEntities = entities;
        ids = new int[oldIds.length * 2];
        entities = new TrackedEntity[oldEntities.length * 2];
        size = 0;
        for (TrackedEntity entity : oldEntities) {
            if (entity != null) {
                put(entity);
            }
        }
    }

    private static int slotOf(int id, int mask) {
        int hash = id * 0x9E3779B9;
        return (hash ^ (hash >>> 16)) & mask;
    }
}
