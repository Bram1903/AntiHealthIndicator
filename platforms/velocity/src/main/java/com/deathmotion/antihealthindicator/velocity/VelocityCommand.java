package com.deathmotion.antihealthindicator.velocity;

import com.deathmotion.antihealthindicator.command.AntiHealthIndicatorCommand;
import com.velocitypowered.api.command.SimpleCommand;
import java.util.List;

final class VelocityCommand implements SimpleCommand {
    private final AntiHealthIndicatorCommand command;

    VelocityCommand(AntiHealthIndicatorCommand command) {
        this.command = command;
    }

    @Override
    public void execute(Invocation invocation) {
        command.execute(new VelocitySender(invocation.source()), invocation.arguments());
    }

    @Override
    public List<String> suggest(Invocation invocation) {
        return command.complete(new VelocitySender(invocation.source()), invocation.arguments());
    }
}
