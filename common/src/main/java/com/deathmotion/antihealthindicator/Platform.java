package com.deathmotion.antihealthindicator;

import com.deathmotion.conduit.api.user.ConduitUser;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

public interface Platform {

    String version();

    Path dataFolder();

    Log logger();

    @Nullable
    Sender player(ConduitUser user);
}
