package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.UUID;

public class JoinListener implements Listener {
    private final BukkitScheduler scheduler;
    private final Plugin plugin;
    private final GameState gameState;
    private final NamespacedKey timeKey;

    public JoinListener(BukkitScheduler scheduler, Plugin plugin, GameState gameState,
                        NamespacedKey timeKey) {
        this.scheduler = scheduler;
        this.plugin = plugin;
        this.gameState = gameState;
        this.timeKey = timeKey;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (gameState.isInDisconnects(player)) {
            gameState.removeDisconnect(player);
        }

        UUID playerId = player.getUniqueId();

        if (!gameState.hasCountdown(playerId)) {
            PersistentDataContainer dataContainer = player.getPersistentDataContainer();

            Countdown countdown;
            if (dataContainer.has(timeKey)) {
                int secondsRemaining = dataContainer.get(timeKey, PersistentDataType.INTEGER)
                        - gameState.getSessionDuration();
                countdown = new Countdown(secondsRemaining, playerId);
            } else if (gameState.hasGameCountdown()) {
                countdown = new Countdown(gameState.getGameTimer(), playerId);
            } else {
                return;
            }

            gameState.addCountdown(playerId, countdown);

            if (!gameState.hasGameCountdown()) {
                countdown.pause();
            } else if (gameState.gameCountdownIsPaused()) {
                countdown.pause();
            }

            scheduler.runTaskTimer(plugin, countdown, 0, 20);
            return;
        }

        // Register a new countdown as the old one stops displaying
        Countdown newCountdown = new Countdown(
                gameState.getCountdown(playerId).getSecondsRemaining(), playerId);

        // Cancelling the task after we know a task has been assigned
        Countdown oldCountdown = gameState.getCountdown(playerId);
        oldCountdown.cancelCountdown();

        // Maintain continuity of pauses
        if (oldCountdown.paused() || !gameState.hasGameCountdown()) {
            newCountdown.pause();
        }

        gameState.addCountdown(playerId, newCountdown);

        scheduler.runTaskTimer(plugin, newCountdown, 0, 20);
    }
}
