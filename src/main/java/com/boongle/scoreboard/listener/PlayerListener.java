package com.boongle.scoreboard.listener;

import com.boongle.scoreboard.board.ScoreboardManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Attaches and cleans up per-player scoreboards on join/quit.
 */
public class PlayerListener implements Listener {

    private final ScoreboardManager scoreboardManager;

    public PlayerListener(ScoreboardManager scoreboardManager) {
        this.scoreboardManager = scoreboardManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        scoreboardManager.handleJoin(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        scoreboardManager.handleQuit(event.getPlayer());
    }
}
