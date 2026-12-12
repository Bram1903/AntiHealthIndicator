package com.deathmotion.antihealthindicator.bungeecord;

import com.deathmotion.antihealthindicator.command.AntiHealthIndicatorCommand;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.TabExecutor;

final class BungeeCordCommand extends Command implements TabExecutor {
    private final AntiHealthIndicatorCommand command;

    BungeeCordCommand(AntiHealthIndicatorCommand command) {
        super("antihealthindicator", null, "ahi");
        this.command = command;
    }

    @Override
    public void execute(CommandSender sender, String[] arguments) {
        command.execute(new BungeeCordSender(sender), arguments);
    }

    @Override
    public Iterable<String> onTabComplete(CommandSender sender, String[] arguments) {
        return command.complete(new BungeeCordSender(sender), arguments);
    }
}
