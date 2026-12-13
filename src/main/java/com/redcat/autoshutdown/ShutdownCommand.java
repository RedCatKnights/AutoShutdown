package com.redcat.autoshutdown;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Handles the /autoshutdown console command and tab completion.
 */
public class ShutdownCommand implements CommandExecutor, TabCompleter {

    private final AutoShutdownPlugin plugin;

    public ShutdownCommand(AutoShutdownPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        LanguageManager lang = plugin.getLanguageManager();

        // Restrict execution strictly to the server console
        if (!(sender instanceof ConsoleCommandSender)) {
            sender.sendMessage(lang.getMessage("command.console-only"));
            return true;
        }

        // Display help when no arguments are provided
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "help":
                sendHelp(sender);
                return true;

            case "status":
                sendStatus(sender);
                return true;

            case "reload":
                plugin.reloadPlugin();
                sender.sendMessage(lang.getMessage("command.reloaded"));
                return true;

            case "auto":
                handleAutoCommand(sender, args);
                return true;

            default:
                sender.sendMessage(lang.getMessage("command.unknown-subcommand"));
                sendHelp(sender);
                return true;
        }
    }

    /**
     * Handles '/autoshutdown auto [true|false]'.
     * Toggles the current state when no boolean argument is specified.
     */
    private void handleAutoCommand(CommandSender sender, String[] args) {
        LanguageManager lang = plugin.getLanguageManager();
        boolean nextState;

        if (args.length == 1) {
            // Toggle current state when no argument is given
            nextState = !plugin.isAutoShutdownEnabled();
        } else if (args[1].equalsIgnoreCase("true")) {
            nextState = true;
        } else if (args[1].equalsIgnoreCase("false")) {
            nextState = false;
        } else {
            sender.sendMessage(lang.getMessage("command.invalid-boolean"));
            return;
        }

        plugin.setAutoShutdownEnabled(nextState);
        if (nextState) {
            sender.sendMessage(lang.getMessage("command.auto-enabled"));
        } else {
            sender.sendMessage(lang.getMessage("command.auto-disabled"));
        }
    }

    /**
     * Sends the multi-line command help message to the sender.
     */
    private void sendHelp(CommandSender sender) {
        for (String line : plugin.getLanguageManager().getMessageList("command.help")) {
            sender.sendMessage(line);
        }
    }

    /**
     * Queries Velocity and sends the current monitoring status to the sender.
     */
    private void sendStatus(CommandSender sender) {
        LanguageManager lang = plugin.getLanguageManager();
        int count = plugin.getVelocityPinger().getCurrentPlayerCount();
        int threshold = plugin.getConfig().getInt("shutdown-delay-minutes", 10);
        int remaining = Math.max(0, threshold - plugin.getIdleCounter());
        boolean enabled = plugin.isAutoShutdownEnabled();

        if (count == -1) {
            sender.sendMessage(lang.getMessage("status.connection-failed"));
            return;
        }

        String stateText = enabled
                ? lang.getMessage("status.state-enabled")
                : lang.getMessage("status.state-disabled");

        String timeText;
        if (!enabled) {
            timeText = lang.getMessage("status.time-disabled");
        } else if (count > 0) {
            timeText = lang.getMessage("status.time-reset");
        } else {
            timeText = lang.getMessage("status.time-remaining")
                    .replace("{remaining}", String.valueOf(remaining));
        }

        sender.sendMessage(lang.getMessage("status.header"));
        sender.sendMessage(lang.getMessage("status.state").replace("{state}", stateText));
        sender.sendMessage(lang.getMessage("status.connected"));
        sender.sendMessage(lang.getMessage("status.players").replace("{count}", String.valueOf(count)));
        sender.sendMessage(lang.getMessage("status.threshold").replace("{threshold}", String.valueOf(threshold)));
        sender.sendMessage(lang.getMessage("status.remaining").replace("{time}", timeText));
        sender.sendMessage(lang.getMessage("status.footer"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof ConsoleCommandSender) || !command.getName().equalsIgnoreCase("autoshutdown")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            return filterCompletions(Arrays.asList("help", "status", "reload", "auto"), args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("auto")) {
            return filterCompletions(Arrays.asList("true", "false"), args[1]);
        }

        return Collections.emptyList();
    }

    /**
     * Filters candidate strings by prefix (case-insensitive).
     */
    private List<String> filterCompletions(List<String> candidates, String input) {
        List<String> result = new ArrayList<>();
        String lowerInput = input.toLowerCase();
        for (String candidate : candidates) {
            if (candidate.startsWith(lowerInput)) {
                result.add(candidate);
            }
        }
        return result;
    }
}