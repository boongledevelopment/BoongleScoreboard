package com.boongle.scoreboard.board;

import com.boongle.scoreboard.config.ConfigManager;
import com.boongle.scoreboard.util.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages flicker-free per-player sidebar scoreboards, custom titles, PlaceholderAPI
 * integration, and Paper 1.20.3+ sidebar number hiding.
 */
public class ScoreboardManager {

    private static final int MAX_LINES = 15;
    private static final String OBJECTIVE_NAME = "boonglesb";

    private final Plugin plugin;
    private final ConfigManager configManager;
    private final Map<UUID, Scoreboard> playerBoards = new ConcurrentHashMap<>();
    private final Set<UUID> hiddenPlayers = ConcurrentHashMap.newKeySet();

    private BukkitTask updateTask;
    private BukkitTask titleTask;
    private int titleFrameIndex = 0;

    private Method papiSetPlaceholders;
    private Method numberFormatMethod;
    private Object blankNumberFormat;

    public ScoreboardManager(Plugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        initReflection();
    }

    private void initReflection() {
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            try {
                Class<?> papi = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                this.papiSetPlaceholders = papi.getMethod("setPlaceholders", Player.class, String.class);
            } catch (Exception ignored) {
            }
        }
        try {
            Class<?> nfClass = Class.forName("io.papermc.paper.scoreboard.numbers.NumberFormat");
            this.blankNumberFormat = nfClass.getMethod("blank").invoke(null);
            this.numberFormatMethod = Objective.class.getMethod("numberFormat", nfClass);
        } catch (Exception ignored) {
        }
    }

    public void start() {
        stop();
        if (!configManager.getConfig().getBoolean("general.enabled", true)) {
            return;
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!hiddenPlayers.contains(player.getUniqueId())) {
                createAndUpdate(player);
            }
        }

        long updateTicks = Math.max(1L, configManager.getConfig().getLong("general.update-interval-ticks", 20L));
        this.updateTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!hiddenPlayers.contains(player.getUniqueId())) {
                    updatePlayer(player);
                }
            }
        }, updateTicks, updateTicks);

        long titleTicks = Math.max(1L, configManager.getConfig().getLong("scoreboard.title-animation-ticks", 20L));
        this.titleTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            List<String> frames = configManager.getConfig().getStringList("scoreboard.title-frames");
            if (frames.size() > 1) {
                titleFrameIndex = (titleFrameIndex + 1) % frames.size();
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!hiddenPlayers.contains(player.getUniqueId())) {
                        updateTitle(player);
                    }
                }
            }
        }, titleTicks, titleTicks);
    }

    public void stop() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
        }
        if (titleTask != null) {
            titleTask.cancel();
            titleTask = null;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            removeBoard(player);
        }
        playerBoards.clear();
    }

    public void reload() {
        titleFrameIndex = 0;
        start();
    }

    public boolean togglePlayer(Player player) {
        UUID uuid = player.getUniqueId();
        if (hiddenPlayers.remove(uuid)) {
            if (configManager.getConfig().getBoolean("general.enabled", true)) {
                createAndUpdate(player);
            }
            return true;
        } else {
            hiddenPlayers.add(uuid);
            removeBoard(player);
            return false;
        }
    }

    public void handleJoin(Player player) {
        if (configManager.getConfig().getBoolean("general.enabled", true)
                && !hiddenPlayers.contains(player.getUniqueId())) {
            createAndUpdate(player);
        }
    }

    public void handleQuit(Player player) {
        playerBoards.remove(player.getUniqueId());
    }

    public void createAndUpdate(Player player) {
        org.bukkit.scoreboard.ScoreboardManager bukkitMgr = Bukkit.getScoreboardManager();
        if (bukkitMgr == null) {
            return;
        }
        Scoreboard board = bukkitMgr.getNewScoreboard();
        Objective obj = board.registerNewObjective(OBJECTIVE_NAME, "dummy", resolveTitle(player));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        applyNumberFormat(obj);

        playerBoards.put(player.getUniqueId(), board);
        player.setScoreboard(board);
        updatePlayer(player);
    }

    public void removeBoard(Player player) {
        playerBoards.remove(player.getUniqueId());
        org.bukkit.scoreboard.ScoreboardManager bukkitMgr = Bukkit.getScoreboardManager();
        if (bukkitMgr != null && player.isOnline()) {
            player.setScoreboard(bukkitMgr.getMainScoreboard());
        }
    }

    public void updatePlayer(Player player) {
        Scoreboard board = playerBoards.get(player.getUniqueId());
        if (board == null) {
            return;
        }
        Objective obj = board.getObjective(OBJECTIVE_NAME);
        if (obj == null) {
            return;
        }

        applyNumberFormat(obj);
        obj.setDisplayName(resolveTitle(player));

        List<String> rawLines = configManager.getConfig().getStringList("scoreboard.lines");
        int count = Math.min(MAX_LINES, rawLines.size());

        // Clear any leftover scores if config shrunk
        for (int i = count; i < MAX_LINES; i++) {
            String entry = lineEntry(i);
            if (board.getEntries().contains(entry)) {
                board.resetScores(entry);
            }
        }

        for (int i = 0; i < count; i++) {
            String line = applyPlaceholders(player, rawLines.get(i));
            String colored = ColorUtil.colorize(line);
            String entry = lineEntry(i);
            String teamName = "bsb_" + i;

            Team team = board.getTeam(teamName);
            if (team == null) {
                team = board.registerNewTeam(teamName);
                team.addEntry(entry);
            }
            setTeamText(team, colored);
            obj.getScore(entry).setScore(count - i);
        }
    }

    private void updateTitle(Player player) {
        Scoreboard board = playerBoards.get(player.getUniqueId());
        if (board == null) {
            return;
        }
        Objective obj = board.getObjective(OBJECTIVE_NAME);
        if (obj != null) {
            obj.setDisplayName(resolveTitle(player));
        }
    }

    private String resolveTitle(Player player) {
        List<String> frames = configManager.getConfig().getStringList("scoreboard.title-frames");
        if (frames.isEmpty()) {
            return ColorUtil.colorize("&#F97316&lBOONGLE");
        }
        int idx = Math.abs(titleFrameIndex) % frames.size();
        return ColorUtil.colorize(applyPlaceholders(player, frames.get(idx)));
    }

    private String applyPlaceholders(Player player, String text) {
        String result = text
                .replace("{player}", player.getName())
                .replace("{online}", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("{max_online}", String.valueOf(Bukkit.getMaxPlayers()))
                .replace("{world}", player.getWorld().getName());

        if (papiSetPlaceholders != null) {
            try {
                Object parsed = papiSetPlaceholders.invoke(null, player, result);
                if (parsed instanceof String s) {
                    result = s;
                }
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    private void applyNumberFormat(Objective obj) {
        if (numberFormatMethod == null) {
            return;
        }
        boolean hide = configManager.getConfig().getBoolean("scoreboard.hide-numbers", true);
        try {
            numberFormatMethod.invoke(obj, hide ? blankNumberFormat : null);
        } catch (Exception ignored) {
        }
    }

    private void setTeamText(Team team, String text) {
        if (text.length() <= 64) {
            team.setPrefix(text);
            team.setSuffix("");
            return;
        }
        int split = 64;
        // Avoid splitting a § color escape in half
        if (text.charAt(split - 1) == ChatColor.COLOR_CHAR) {
            split--;
        }
        String prefix = text.substring(0, split);
        String lastColors = ChatColor.getLastColors(prefix);
        String suffix = lastColors + text.substring(split);
        if (suffix.length() > 64) {
            suffix = suffix.substring(0, 64);
        }
        team.setPrefix(prefix);
        team.setSuffix(suffix);
    }

    private String lineEntry(int index) {
        ChatColor[] colors = ChatColor.values();
        return colors[index % colors.length].toString() + ChatColor.RESET;
    }
}
