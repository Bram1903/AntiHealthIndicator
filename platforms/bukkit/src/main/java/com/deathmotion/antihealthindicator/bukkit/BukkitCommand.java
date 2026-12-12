package com.deathmotion.antihealthindicator.bukkit;

import com.deathmotion.antihealthindicator.command.AntiHealthIndicatorCommand;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;

final class BukkitCommand implements TabExecutor {
    private final AntiHealthIndicatorCommand command;

    BukkitCommand(AntiHealthIndicatorCommand command) {
        this.command = command;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command bukkitCommand, String label, String[] arguments) {
        command.execute(new BukkitSender(sender), arguments);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command bukkitCommand, String label, String[] arguments) {
        return command.complete(new BukkitSender(sender), arguments);
    }
}
