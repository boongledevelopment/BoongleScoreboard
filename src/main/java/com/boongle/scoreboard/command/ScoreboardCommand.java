package com.boongle.scoreboard.command;

import com.boongle.scoreboard.board.ScoreboardManager;
import com.boongle.scoreboard.config.ConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Handles /boonglescoreboard &lt;reload|toggle|togglenumbers|help&gt;.
 */
public class ScoreboardCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("toggle", "togglenumbers", "reload", "help");

    private final ConfigManager configManager;
    private final ScoreboardManager scoreboardManager;

    public ScoreboardCommand(ConfigManager configManager, ScoreboardManager scoreboardManager) {
        this.configManager = configManager;
        this.scoreboardManager = scoreboardManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            configManager.sendMessageList(sender, "admin.help");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "toggle" -> {
                if (!(sender instanceof Player player)) {
                    configManager.sendMessage(sender, "player-only");
                    return true;
                }
                if (!player.hasPermission("boonglescoreboard.use")) {
                    configManager.sendMessage(player, "no-permission");
                    return true;
                }
                boolean shown = scoreboardManager.togglePlayer(player);
                configManager.sendMessage(player, shown ? "toggle-shown" : "toggle-hidden");
            }
            case "togglenumbers" -> {
                if (!sender.hasPermission("boonglescoreboard.admin")) {
                    configManager.sendMessage(sender, "no-permission");
                    return true;
                }
                boolean hidden = configManager.toggleSetting("scoreboard.hide-numbers", true);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    scoreboardManager.updatePlayer(p);
                }
                configManager.sendMessage(sender, hidden ? "admin.numbers-hidden" : "admin.numbers-shown");
            }
            case "reload" -> {
                if (!sender.hasPermission("boonglescoreboard.admin")) {
                    configManager.sendMessage(sender, "no-permission");
                    return true;
                }
                configManager.loadAndMerge();
                scoreboardManager.reload();
                configManager.sendMessage(sender, "admin.reload-success");
            }
            default -> configManager.sendMessageList(sender, "admin.help");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        String prefix = args[0].toLowerCase();
        List<String> matches = new ArrayList<>();
        for (String sub : SUBCOMMANDS) {
            if ((sub.equals("reload") || sub.equals("togglenumbers")) && !sender.hasPermission("boonglescoreboard.admin")) {
                continue;
            }
            if (sub.startsWith(prefix)) {
                matches.add(sub);
            }
        }
        return matches;
    }
}
