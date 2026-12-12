package com.deathmotion.antihealthindicator.update;

import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;
import com.deathmotion.antihealthindicator.settings.Settings;
import com.deathmotion.conduit.api.event.ConduitListeners;
import com.deathmotion.conduit.api.event.ListenerRegistry;
import com.deathmotion.conduit.api.event.user.UserEvent;
import com.deathmotion.conduit.api.event.user.UserEventContext;
import com.deathmotion.conduit.api.user.ConduitUser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

public final class UpdateChecker implements ConduitListeners {
    public static final String PERMISSION = "AntiHealthIndicator.Notify";
    private static final String DOWNLOAD = "https://modrinth.com/plugin/antihealthindicator";
    private static final URI LATEST_RELEASE =
            URI.create("https://api.github.com/repos/Bram1903/AntiHealthIndicator/releases/latest");
    private static final Pattern TAG = Pattern.compile("\"tag_name\"\\s*:\\s*\"[vV]?([^\"]+)\"");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final Platform platform;
    private final Supplier<Settings> settings;
    private volatile @Nullable String newerVersion;

    public UpdateChecker(Platform platform, Supplier<Settings> settings) {
        this.platform = platform;
        this.settings = settings;
    }

    @Override
    public void register(ListenerRegistry listeners) {
        listeners.listen(UserEvent.PLAYER_AVAILABLE, this::playerAvailable);
    }

    public void check() {
        Thread.ofVirtual().name("AntiHealthIndicator update check").start(this::fetch);
    }

    private void playerAvailable(ConduitUser user, UserEventContext context) {
        String newer = newerVersion;
        if (newer == null || !settings.get().updateCheck().notifyInGame()) {
            return;
        }
        Sender player = platform.player(user);
        if (player != null && player.hasPermission(PERMISSION)) {
            player.sendMessage("§aAntiHealthIndicator " + newer + " is available: §f" + DOWNLOAD);
        }
    }

    private void fetch() {
        String latest = latestRelease();
        if (latest == null || !isNewer(latest, platform.version())) {
            return;
        }
        newerVersion = latest;
        if (settings.get().updateCheck().printToConsole()) {
            String running = platform.version();
            platform.logger()
                    .info("Version " + latest + " is available, this server runs " + running + ": " + DOWNLOAD);
        }
    }

    private @Nullable String latestRelease() {
        HttpRequest request =
                HttpRequest.newBuilder(LATEST_RELEASE).timeout(TIMEOUT).build();
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build()) {
            Matcher tag = TAG.matcher(
                    client.send(request, HttpResponse.BodyHandlers.ofString()).body());
            return tag.find() ? tag.group(1) : null;
        } catch (IOException e) {
            platform.logger().debug("Cannot check for a newer version: " + e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    private static boolean isNewer(String candidate, String current) {
        int[] candidateParts = numbers(candidate);
        int[] currentParts = numbers(current);
        for (int i = 0; i < candidateParts.length; i++) {
            if (candidateParts[i] != currentParts[i]) {
                return candidateParts[i] > currentParts[i];
            }
        }
        return false;
    }

    private static int[] numbers(String version) {
        int[] parts = new int[3];
        String[] written = version.split("[-+]", 2)[0].split("\\.");
        for (int i = 0; i < parts.length && i < written.length; i++) {
            try {
                parts[i] = Integer.parseInt(written[i]);
            } catch (NumberFormatException ignored) {
                return parts;
            }
        }
        return parts;
    }
}
