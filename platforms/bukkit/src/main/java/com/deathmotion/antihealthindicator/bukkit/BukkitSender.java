package com.deathmotion.antihealthindicator.bukkit;

import com.deathmotion.antihealthindicator.Sender;
import org.bukkit.command.CommandSender;

record BukkitSender(CommandSender sender) implements Sender {

    @Override
    public boolean hasPermission(String permission) {
        return sender.hasPermission(permission);
    }

    @Override
    public void sendMessage(String message) {
        sender.sendMessage(message);
    }
}
