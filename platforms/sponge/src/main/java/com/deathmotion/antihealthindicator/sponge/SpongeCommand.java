package com.deathmotion.antihealthindicator.sponge;

import com.deathmotion.antihealthindicator.command.AntiHealthIndicatorCommand;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import org.spongepowered.api.command.Command;
import org.spongepowered.api.command.CommandCause;
import org.spongepowered.api.command.CommandCompletion;
import org.spongepowered.api.command.CommandResult;
import org.spongepowered.api.command.parameter.ArgumentReader;

final class SpongeCommand implements Command.Raw {
    private static final Component DESCRIPTION =
            Component.text("Shows information about AntiHealthIndicator or reloads its configuration.");
    private static final Component USAGE = Component.text("[info|reload]");

    private final AntiHealthIndicatorCommand command;

    SpongeCommand(AntiHealthIndicatorCommand command) {
        this.command = command;
    }

    @Override
    public CommandResult process(CommandCause cause, ArgumentReader.Mutable arguments) {
        command.execute(sender(cause), words(arguments));
        return CommandResult.success();
    }

    @Override
    public List<CommandCompletion> complete(CommandCause cause, ArgumentReader.Mutable arguments) {
        List<CommandCompletion> completions = new ArrayList<>();
        for (String name : command.complete(sender(cause), words(arguments))) {
            completions.add(CommandCompletion.of(name));
        }
        return completions;
    }

    @Override
    public boolean canExecute(CommandCause cause) {
        return true;
    }

    @Override
    public Optional<Component> shortDescription(CommandCause cause) {
        return Optional.of(DESCRIPTION);
    }

    @Override
    public Optional<Component> extendedDescription(CommandCause cause) {
        return Optional.empty();
    }

    @Override
    public Component usage(CommandCause cause) {
        return USAGE;
    }

    private static SpongeSender sender(CommandCause cause) {
        return new SpongeSender(cause.subject(), cause.audience());
    }

    // split as Bukkit does, so a space typed last asks to complete an empty word
    private static String[] words(ArgumentReader.Mutable arguments) {
        return arguments.remaining().split(" ", -1);
    }
}
