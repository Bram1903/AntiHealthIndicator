package com.deathmotion.antihealthindicator.tracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.deathmotion.antihealthindicator.Fakes;
import com.deathmotion.antihealthindicator.viewer.TrackedEntity;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.packet.AttachmentStageListener;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.Packet;
import com.deathmotion.conduit.api.packet.PacketType;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.Login;
import com.deathmotion.conduit.api.packet.play.clientbound.Respawn;
import com.deathmotion.conduit.api.packet.play.clientbound.StartConfiguration;
import com.deathmotion.conduit.api.release.GameData;
import com.deathmotion.conduit.api.release.Release;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.entity.EntityType;
import com.deathmotion.conduit.api.world.entity.attribute.DefaultAttributes;
import com.deathmotion.conduit.api.world.level.respawn.RespawnOutcome;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EntityTrackerTest {
    private static final int VIEWER = 1;
    private static final int ZOMBIE = 5;
    private static final int ITEM = 6;

    private final Map<PacketType<?>, AttachmentStageListener<?, ?, ?>> listeners = new HashMap<>();
    private final GameData data = gameData();
    private final Viewer viewer = new Viewer(Fakes.user(
            Release.V26_4,
            VIEWER,
            new ArrayList<>(),
            Map.of(VIEWER, EntityType.PLAYER, ZOMBIE, EntityType.ZOMBIE, ITEM, EntityType.ITEM)));
    private final EntityTracker tracker;

    EntityTrackerTest() {
        Attachment<?> viewers = Fakes.answering(Attachment.class, Map.of());
        tracker = new EntityTracker(cast(viewers));
        tracker.register(Fakes.answering(ListenerRegistry.class, Map.of("listen", arguments -> {
            listeners.put((PacketType<?>) arguments[1], (AttachmentStageListener<?, ?, ?>) arguments[3]);
            return null;
        })));
    }

    @Test
    void aLivingEntityIsTrackedByTheTypeConduitKeeps() {
        TrackedEntity zombie = tracker.entity(ZOMBIE, viewer, data);
        assertNotNull(zombie);
        assertEquals(20.0f, zombie.shownMaxHealth());
        assertSame(zombie, tracker.entity(ZOMBIE, viewer, data));
    }

    @Test
    void theViewerAndAnEntityWithoutHealthAreNotTracked() {
        assertNull(tracker.entity(VIEWER, viewer, data));
        assertNull(tracker.entity(ITEM, viewer, data));
        assertNull(tracker.entity(99, viewer, data));
        assertEquals(0, viewer.entities().size());
    }

    // a proxy moves a player to another server with a login before 1.20.2 and a configuration from it
    @Test
    void aMoveToAnotherServerForgetsEveryEntity() {
        track();
        handle(Play.Clientbound.LOGIN, Login.class, context(null));
        assertForgotten();

        track();
        handle(Play.Clientbound.START_CONFIGURATION, StartConfiguration.class, context(null));
        assertForgotten();

        track();
        handle(Play.Clientbound.RESPAWN, Respawn.class, context(outcome(true)));
        assertForgotten();
    }

    @Test
    void aRespawnThatKeepsTheLevelKeepsTheEntities() {
        track();
        handle(Play.Clientbound.RESPAWN, Respawn.class, context(outcome(false)));
        assertEquals(1, viewer.entities().size());
    }

    private void track() {
        tracker.entity(ZOMBIE, viewer, data);
        viewer.vehicleId(ZOMBIE);
    }

    private void assertForgotten() {
        assertEquals(0, viewer.entities().size());
        assertEquals(Viewer.NO_VEHICLE, viewer.vehicleId());
    }

    private <P extends Packet> void handle(PacketType<?> type, Class<P> packetClass, ListenContext context) {
        AttachmentStageListener<P, Viewer, ListenContext> listener = cast(listeners.get(type));
        listener.handle(Fakes.answering(packetClass, Map.of()), viewer, context);
    }

    private static ListenContext context(RespawnOutcome outcome) {
        return Fakes.answering(ListenContext.class, Map.of("respawnOutcome", arguments -> outcome));
    }

    private static RespawnOutcome outcome(boolean replacesLevel) {
        return Fakes.answering(RespawnOutcome.class, Map.of("replacesLevel", arguments -> replacesLevel));
    }

    private static GameData gameData() {
        DefaultAttributes defaults = Fakes.answering(
                DefaultAttributes.class,
                Map.of(
                        "hasAttributes", arguments -> !arguments[0].equals(EntityType.ITEM),
                        "value", arguments -> 20.0));
        return Fakes.answering(GameData.class, Map.of("defaultAttributes", arguments -> defaults));
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }
}
