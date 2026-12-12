package com.deathmotion.antihealthindicator.command;

import com.deathmotion.antihealthindicator.Sender;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AntiHealthIndicatorCommand {
    public static final String INFO_PERMISSION = "AntiHealthIndicator.Info";
    public static final String RELOAD_PERMISSION = "AntiHealthIndicator.Reload";
    private static final String INFO = "info";
    private static final String RELOAD = "reload";
    private static final String WEBSITE = "https://github.com/Bram1903/AntiHealthIndicator";

    private final String version;
    private final Runnable reload;

    public AntiHealthIndicatorCommand(String version, Runnable reload) {
        this.version = version;
        this.reload = reload;
    }

    public void execute(Sender sender, String[] arguments) {
        String name = arguments.length == 0 ? "" : arguments[0].toLowerCase(Locale.ROOT);
        if (name.equals(INFO) && sender.hasPermission(INFO_PERMISSION)) {
            sender.sendMessage("§a● §7Running §aAntiHealthIndicator v" + version + " §7by §aBram §7- §f" + WEBSITE);
        } else if (name.equals(RELOAD) && sender.hasPermission(RELOAD_PERMISSION)) {
            reload.run();
            sender.sendMessage("§a● The configuration has been reloaded!");
        } else {
            help(sender);
        }
    }

    public List<String> complete(Sender sender, String[] arguments) {
        if (arguments.length != 1) {
            return List.of();
        }
        String typed = arguments[0].toLowerCase(Locale.ROOT);
        List<String> names = new ArrayList<>();
        for (String name : usable(sender)) {
            if (name.startsWith(typed)) {
                names.add(name);
            }
        }
        return names;
    }

    private void help(Sender sender) {
        List<String> usable = usable(sender);
        if (usable.isEmpty()) {
            sender.sendMessage("§cYou do not have permission to use this command.");
            return;
        }
        sender.sendMessage("§6§lAntiHealthIndicator Commands");
        for (String name : usable) {
            String purpose = name.equals(INFO) ? "Show plugin information." : "Reload the plugin configuration.";
            sender.sendMessage("§8- §6/ahi " + name + " §7- " + purpose);
        }
    }

    private static List<String> usable(Sender sender) {
        List<String> names = new ArrayList<>(2);
        if (sender.hasPermission(INFO_PERMISSION)) {
            names.add(INFO);
        }
        if (sender.hasPermission(RELOAD_PERMISSION)) {
            names.add(RELOAD);
        }
        return names;
    }
}
