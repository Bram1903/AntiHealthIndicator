package com.deathmotion.antihealthindicator.bungeecord;

import com.deathmotion.antihealthindicator.Sender;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;

record BungeeCordSender(CommandSender sender) implements Sender {

    @Override
    public boolean hasPermission(String permission) {
        return sender.hasPermission(permission);
    }

    @Override
    public void sendMessage(String message) {
        sender.sendMessage(TextComponent.fromLegacy(message));
    }
}
