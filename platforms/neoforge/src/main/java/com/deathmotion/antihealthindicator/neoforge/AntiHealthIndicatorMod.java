package com.deathmotion.antihealthindicator.neoforge;

import com.deathmotion.antihealthindicator.AntiHealthIndicator;
import com.deathmotion.conduit.api.neoforge.ConduitNeoForge;
import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod("antihealthindicator")
public final class AntiHealthIndicatorMod {
    // NeoForge 1.20.2 to 1.20.4 constructs every mod at once, so Conduit is there only from the common setup
    private static final List<String> CONSTRUCTED_AT_ONCE = List.of("1.20.2", "1.20.3", "1.20.4");

    // a client loads the mod too, where Conduit makes nothing
    public AntiHealthIndicatorMod(ModContainer mod, IEventBus events, Dist dist) {
        if (dist != Dist.DEDICATED_SERVER) {
            return;
        }
        if (CONSTRUCTED_AT_ONCE.contains(minecraft())) {
            events.addListener(FMLCommonSetupEvent.class, setup -> enable(mod));
        } else {
            enable(mod);
        }
    }

    private static void enable(ModContainer mod) {
        new AntiHealthIndicator(ConduitNeoForge.register(mod), new NeoForgePlatform(mod)).enable();
    }

    private static String minecraft() {
        return ModList.get()
                .getModContainerById("minecraft")
                .orElseThrow()
                .getModInfo()
                .getVersion()
                .toString();
    }
}
