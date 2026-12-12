package com.deathmotion.antihealthindicator.velocity;

import com.deathmotion.antihealthindicator.Sender;
import com.velocitypowered.api.command.CommandSource;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

record VelocitySender(CommandSource source) implements Sender {

    @Override
    public boolean hasPermission(String permission) {
        return source.hasPermission(permission);
    }

    @Override
    public void sendMessage(String message) {
        source.sendMessage(LegacyComponentSerializer.legacySection().deserialize(message));
    }
}
