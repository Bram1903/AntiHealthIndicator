package com.deathmotion.antihealthindicator.sponge;

import com.deathmotion.antihealthindicator.Sender;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.spongepowered.api.service.permission.Subject;

record SpongeSender(Subject subject, Audience audience) implements Sender {

    @Override
    public boolean hasPermission(String permission) {
        return subject.hasPermission(permission);
    }

    @Override
    public void sendMessage(String message) {
        audience.sendMessage(LegacyComponentSerializer.legacySection().deserialize(message));
    }
}
