package com.deathmotion.antihealthindicator.tracker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.deathmotion.antihealthindicator.Fakes;
import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.ConduitPlugin;
import com.deathmotion.conduit.api.collection.IntList;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.packet.AttachmentStageListener;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.PacketType;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.SetEntityData;
import com.deathmotion.conduit.api.packet.play.clientbound.SetPassengers;
import com.deathmotion.conduit.api.packet.play.clientbound.UpdateAttributes;
import com.deathmotion.conduit.api.packet.play.clientbound.UpdateAttributes.AttributeSnapshot;
import com.deathmotion.conduit.api.release.GameData;
import com.deathmotion.conduit.api.release.Release;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.entity.Attribute;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.entity.attribute.AttributeRanges;
import com.deathmotion.conduit.api.world.entity.attribute.DefaultAttributes;
import com.deathmotion.conduit.api.world.entity.data.EntityData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VehicleTrackerTest {
    private static final int VIEWER = 1;
    private static final int HORSE = 7;
    private static final int OTHER_HORSE = 8;
    private static final Settings SETTINGS = new Settings(
            Settings.DEFAULTS.updateCheck(),
            false,
            true,
            true,
            new Settings.Entities(true, false, true, true, 20.0f, false, true, true),
            Settings.DEFAULTS.items(),
            true);
    private static final String REAL =
            "attributes 7 [movement_speed 0.3375, max_health 30.0, scale 1.5], health 7 25.0";
    private static final String HIDDEN = "attributes 7 [movement_speed 0.225, max_health 53.0], health 7 20.0";

    private final List<Object> sent = new ArrayList<>();
    private final Map<Object, Map<String, Object>> written = new IdentityHashMap<>();
    private final Map<PacketType<?>, AttachmentStageListener<?, ?, ?>> listeners = new HashMap<>();
    private Viewer viewer;
    private ListenContext context;

    @BeforeEach
    void setUp() {
        viewer = new Viewer(Fakes.user(
                Release.V26_4, VIEWER, sent, Map.of(HORSE, EntityType.HORSE, OTHER_HORSE, EntityType.HORSE)));
        viewer.entities().put(horse(HORSE));
        viewer.entities().put(horse(OTHER_HORSE));
        context = Fakes.answering(ListenContext.class, Map.of("data", arguments -> gameData()));
        ConduitPlugin conduit = Fakes.answering(
                ConduitPlugin.class, Map.of("packet", arguments -> packet((PacketType<?>) arguments[0])));
        ListenerRegistry registry = Fakes.answering(ListenerRegistry.class, Map.of("listen", arguments -> {
            listeners.put((PacketType<?>) arguments[1], (AttachmentStageListener<?, ?, ?>) arguments[3]);
            return null;
        }));
        Attachment<?> viewers = Fakes.answering(Attachment.class, Map.of());
        new VehicleTracker(cast(viewers), new VehicleReveal(conduit, () -> SETTINGS)).register(registry);
    }

    @Test
    void mountingSendsTheRealValuesAndLeavingTheHiddenOnes() {
        passengers(HORSE, VIEWER);
        assertEquals(REAL, sent());

        passengers(HORSE);
        assertEquals(HIDDEN, sent());
        assertEquals(Viewer.NO_VEHICLE, viewer.vehicleId());
    }

    @Test
    void mountingAgainSendsTheRealValuesAgain() {
        passengers(HORSE, VIEWER);
        passengers(HORSE);
        sent.clear();

        passengers(HORSE, VIEWER);
        assertEquals(REAL, sent());
    }

    @Test
    void switchingVehiclesHidesTheFirstBeforeShowingTheSecond() {
        passengers(HORSE, VIEWER);
        sent.clear();

        passengers(OTHER_HORSE, VIEWER);
        assertEquals(HIDDEN + ", " + REAL.replace(" 7 ", " 8 "), sent());
        assertEquals(OTHER_HORSE, viewer.vehicleId());
    }

    @Test
    void anotherPassengerChangesNothing() {
        passengers(HORSE, VIEWER);
        sent.clear();

        passengers(HORSE, VIEWER, 99);
        assertEquals("", sent());
    }

    private static TrackedEntity horse(int id) {
        TrackedEntity horse = new TrackedEntity(id, EntityType.HORSE, 53.0f);
        horse.rememberReal(AttributeSnapshot.of(Attribute.MOVEMENT_SPEED, 0.3375));
        horse.rememberReal(AttributeSnapshot.of(Attribute.MAX_HEALTH, 30.0));
        horse.rememberReal(AttributeSnapshot.of(Attribute.SCALE, 1.5));
        horse.realHealth(25.0f);
        return horse;
    }

    private void passengers(int vehicle, int... passengers) {
        SetPassengers packet = Fakes.answering(
                SetPassengers.class,
                Map.of("vehicle", arguments -> vehicle, "passengers", arguments -> IntList.of(passengers)));
        AttachmentStageListener<SetPassengers, Viewer, ListenContext> listener =
                cast(listeners.get(Play.Clientbound.SET_PASSENGERS));
        listener.handle(packet, viewer, context);
    }

    private String sent() {
        List<String> described = new ArrayList<>();
        for (Object packet : sent) {
            Map<String, Object> fields = written.get(packet);
            if (packet instanceof UpdateAttributes attributes) {
                List<String> snapshots = new ArrayList<>();
                for (AttributeSnapshot snapshot : attributes.attributes()) {
                    snapshots.add(snapshot.attribute().identifier().path() + " " + snapshot.base());
                }
                described.add("attributes " + fields.get("entityId") + " " + snapshots);
            } else {
                described.add("health " + fields.get("entityId") + " " + fields.get("health"));
            }
        }
        sent.clear();
        return String.join(", ", described);
    }

    private Object packet(PacketType<?> type) {
        Map<String, Object> fields = new HashMap<>();
        EntityData data =
                Fakes.answering(EntityData.class, Map.of("set", arguments -> fields.put("health", arguments[1])));
        Class<?> packetClass =
                type == Play.Clientbound.UPDATE_ATTRIBUTES ? UpdateAttributes.class : SetEntityData.class;
        Object packet = Fakes.recording(packetClass, fields, Map.of("entityData", arguments -> data));
        written.put(packet, fields);
        return packet;
    }

    private static GameData gameData() {
        Map<Attribute, Double> horseDefaults = Map.of(Attribute.MOVEMENT_SPEED, 0.225, Attribute.MAX_HEALTH, 53.0);
        DefaultAttributes defaults = Fakes.answering(
                DefaultAttributes.class, Map.of("value", arguments -> horseDefaults.get((Attribute) arguments[1])));
        AttributeRanges ranges = Fakes.answering(
                AttributeRanges.class,
                Map.of("value", arguments -> ((AttributeSnapshot) arguments[0]).base(), "range", arguments -> null));
        return Fakes.answering(
                GameData.class,
                Map.of("defaultAttributes", arguments -> defaults, "attributeRanges", arguments -> ranges));
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }
}
