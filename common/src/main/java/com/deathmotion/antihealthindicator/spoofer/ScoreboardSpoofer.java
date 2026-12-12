package com.deathmotion.antihealthindicator.spoofer;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.SetObjective;
import com.deathmotion.conduit.api.packet.play.clientbound.SetScore;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.scores.ObjectiveRenderType;
import java.util.function.Supplier;

public final class ScoreboardSpoofer implements ConduitListeners {
    // the hearts column draws no heart for a score below 1
    private static final Integer HIDDEN_SCORE = -1;

    private final Attachment<Viewer> viewers;
    private final Supplier<Settings> settings;

    public ScoreboardSpoofer(Attachment<Viewer> viewers, Supplier<Settings> settings) {
        this.viewers = viewers;
        this.settings = settings;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.SET_OBJECTIVE, Priority.LATEST, this::objective);
        listeners.listen(viewers, Play.Clientbound.SET_SCORE, Priority.LATEST, this::score);
    }

    private void objective(SetObjective packet, Viewer viewer, ListenContext context) {
        boolean removed = SetObjective.Action.REMOVE.equals(packet.action());
        if (!removed && ObjectiveRenderType.HEARTS.equals(packet.renderType())) {
            viewer.heartsObjectives().add(packet.objectiveName());
        } else {
            viewer.heartsObjectives().remove(packet.objectiveName());
        }
    }

    private void score(SetScore packet, Viewer viewer, ListenContext context) {
        boolean hidden = !viewer.bypassed()
                && settings.get().scoreboard()
                && viewer.heartsObjectives().contains(packet.objectiveName())
                && !packet.owner().equals(viewer.user().name())
                && packet.score() != null;
        if (hidden) {
            packet.score(HIDDEN_SCORE);
        }
    }
}
