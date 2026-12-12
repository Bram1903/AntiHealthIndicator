package com.deathmotion.antihealthindicator.settings;

public record Settings(
        UpdateCheck updateCheck,
        boolean saturation,
        boolean gameMode,
        boolean scoreboard,
        Entities entities,
        Items items,
        boolean attributes) {

    public static final Settings DEFAULTS = new Settings(
            new UpdateCheck(true, true, true),
            false,
            true,
            true,
            new Entities(true, false, true, true, 20.0f, true, true, true),
            new Items(true, true, true, true),
            true);

    public record UpdateCheck(boolean enabled, boolean printToConsole, boolean notifyInGame) {}

    public record Entities(
            boolean enabled,
            boolean playersOnly,
            boolean air,
            boolean health,
            float healthValue,
            boolean randomHealth,
            boolean absorption,
            boolean score) {}

    public record Items(boolean enabled, boolean count, boolean durability, boolean enchantments) {}
}
