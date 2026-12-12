package com.deathmotion.antihealthindicator.viewer;

import com.deathmotion.antihealthindicator.Platform;
import com.deathmotion.antihealthindicator.Sender;

public final class Bypass {
    public static final String PERMISSION = "AntiHealthIndicator.Bypass";

    private final Platform platform;

    public Bypass(Platform platform) {
        this.platform = platform;
    }

    public void check(Viewer viewer) {
        Sender player = platform.player(viewer.user());
        if (player != null && player.hasPermission(PERMISSION)) {
            viewer.bypass();
        }
    }
}
