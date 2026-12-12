package com.deathmotion.antihealthindicator.spoofer;

import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.antihealthindicator.viewer.Viewer;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.Priority;
import com.deathmotion.conduit.api.event.packet.context.ListenContext;
import com.deathmotion.conduit.api.packet.play.Play;
import com.deathmotion.conduit.api.packet.play.clientbound.PlayerInfo;
import com.deathmotion.conduit.api.packet.play.clientbound.PlayerInfoUpdate;
import com.deathmotion.conduit.api.user.Attachment;
import com.deathmotion.conduit.api.world.entity.player.GameMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public final class GameModeSpoofer implements ConduitListeners {
    private final Attachment<Viewer> viewers;
    private final Supplier<Settings> settings;

    public GameModeSpoofer(Attachment<Viewer> viewers, Supplier<Settings> settings) {
        this.viewers = viewers;
        this.settings = settings;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(viewers, Play.Clientbound.PLAYER_INFO, Priority.LATEST, this::playerInfo);
        listeners.listen(viewers, Play.Clientbound.PLAYER_INFO_UPDATE, Priority.LATEST, this::playerInfoUpdate);
    }

    private void playerInfo(PlayerInfo packet, Viewer viewer, ListenContext context) {
        PlayerInfo.Action action = packet.action();
        boolean carriesGameMode =
                action.equals(PlayerInfo.Action.ADD_PLAYER) || action.equals(PlayerInfo.Action.UPDATE_GAME_MODE);
        if (!carriesGameMode || !spoofs(viewer)) {
            return;
        }
        List<PlayerInfo.PlayerUpdate> entries = packet.entries();
        List<PlayerInfo.PlayerUpdate> spoofed = null;
        for (int i = 0; i < entries.size(); i++) {
            PlayerInfo.PlayerUpdate entry = entries.get(i);
            if (hides(entry.gameMode(), entry.profileId(), viewer)) {
                spoofed = spoofed == null ? new ArrayList<>(entries) : spoofed;
                spoofed.set(i, entry.withGameMode(GameMode.SURVIVAL));
            }
        }
        if (spoofed != null) {
            packet.entries(spoofed);
        }
    }

    private void playerInfoUpdate(PlayerInfoUpdate packet, Viewer viewer, ListenContext context) {
        if (!packet.actions().contains(PlayerInfoUpdate.Action.UPDATE_GAME_MODE) || !spoofs(viewer)) {
            return;
        }
        List<PlayerInfoUpdate.Entry> entries = packet.entries();
        List<PlayerInfoUpdate.Entry> spoofed = null;
        for (int i = 0; i < entries.size(); i++) {
            PlayerInfoUpdate.Entry entry = entries.get(i);
            if (hides(entry.gameMode(), entry.profileId(), viewer)) {
                spoofed = spoofed == null ? new ArrayList<>(entries) : spoofed;
                spoofed.set(i, entry.withGameMode(GameMode.SURVIVAL));
            }
        }
        if (spoofed != null) {
            packet.entries(spoofed);
        }
    }

    private boolean spoofs(Viewer viewer) {
        return !viewer.bypassed() && settings.get().gameMode();
    }

    private static boolean hides(@Nullable GameMode gameMode, UUID player, Viewer viewer) {
        // the client takes its own entry as its own game mode, and draws a spectator as a head only
        return gameMode != null
                && !gameMode.equals(GameMode.SURVIVAL)
                && !gameMode.equals(GameMode.SPECTATOR)
                && !player.equals(viewer.user().uniqueId());
    }
}
