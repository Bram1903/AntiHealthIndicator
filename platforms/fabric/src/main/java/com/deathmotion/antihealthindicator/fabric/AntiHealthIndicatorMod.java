package com.deathmotion.antihealthindicator.fabric;

import com.deathmotion.antihealthindicator.AntiHealthIndicator;
import com.deathmotion.conduit.api.fabric.ConduitFabric;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class AntiHealthIndicatorMod implements ModInitializer {
    private static final String ID = "antihealthindicator";

    // Conduit is made in preLaunch, which Fabric Loader runs for every mod before any main entrypoint
    @Override
    public void onInitialize() {
        FabricLoader loader = FabricLoader.getInstance();
        ModContainer mod = loader.getModContainer(ID).orElseThrow();
        new AntiHealthIndicator(
                        ConduitFabric.register(mod),
                        new FabricPlatform(mod, loader.getConfigDir().resolve(ID)))
                .enable();
    }
}
