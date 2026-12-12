package com.deathmotion.antihealthindicator.minestom;

import com.deathmotion.antihealthindicator.AntiHealthIndicator;
import com.deathmotion.conduit.api.minestom.ConduitMinestom;
import java.nio.file.Path;

public final class AntiHealthIndicatorMinestom {
    private static final String NAME = "AntiHealthIndicator";

    private AntiHealthIndicatorMinestom() {}

    // Minestom has no plugins: the server's main calls this once Conduit is installed and before the server starts
    public static void install(Path folder) {
        MinestomPlatform platform = new MinestomPlatform(folder);
        new AntiHealthIndicator(ConduitMinestom.register(NAME, platform.version()), platform).enable();
    }
}
