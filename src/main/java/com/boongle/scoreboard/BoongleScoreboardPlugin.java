package com.boongle.scoreboard;

import com.boongle.scoreboard.board.ScoreboardManager;
import com.boongle.scoreboard.command.ScoreboardCommand;
import com.boongle.scoreboard.config.ConfigManager;
import com.boongle.scoreboard.listener.PlayerListener;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main entrypoint for the BoongleScoreboard plugin.
 */
public class BoongleScoreboardPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private ScoreboardManager scoreboardManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.loadAndMerge();

        this.scoreboardManager = new ScoreboardManager(this, configManager);
        this.scoreboardManager.start();

        getServer().getPluginManager().registerEvents(new PlayerListener(scoreboardManager), this);

        PluginCommand cmd = getCommand("boonglescoreboard");
        if (cmd != null) {
            ScoreboardCommand executor = new ScoreboardCommand(configManager, scoreboardManager);
            cmd.setExecutor(executor);
            cmd.setTabCompleter(executor);
        }

        getLogger().info("BoongleScoreboard v" + getDescription().getVersion() + " enabled successfully!");
    }

    @Override
    public void onDisable() {
        if (scoreboardManager != null) {
            scoreboardManager.stop();
        }
        getLogger().info("BoongleScoreboard disabled.");
    }
}
