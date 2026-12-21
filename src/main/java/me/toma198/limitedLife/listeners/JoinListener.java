package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import org.bukkit.Bukkit;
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

    public JoinListener(BukkitScheduler scheduler, Plugin plugin, GameState gameState) {
        this.scheduler = scheduler;
        this.plugin = plugin;
        this.gameState = gameState;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // No point adding a timer to the joining player if the session isn't running
        /*
        if (!gameState.hasGameCountdown()) {
            System.out.println("No game countdown");
            return;
        }
         */

        UUID playerId = event.getPlayer().getUniqueId();

        if (!gameState.hasCountdown(playerId)) {
            System.out.println("Doesn't have countdown");

            Player player = Bukkit.getPlayer(playerId);
            PersistentDataContainer dataContainer = player.getPersistentDataContainer();

            Countdown countdown;

            NamespacedKey key = new NamespacedKey(plugin, "time");
            System.out.println(key);
            System.out.println(dataContainer.has(key));
            System.out.println(dataContainer);
            if (dataContainer.has(key)) {
                System.out.println("Has time saved to player");

                int secondsRemaining = dataContainer.get(key, PersistentDataType.INTEGER)
                        - gameState.getSessionDuration();
                System.out.println(dataContainer.get(key, PersistentDataType.INTEGER));

                countdown = new Countdown(secondsRemaining, playerId);
            } else if (gameState.hasGameCountdown()) {
                countdown = new Countdown(gameState.getGameTimer(), playerId);
            } else {
                return;
            }

            gameState.addCountdown(playerId, countdown);

            if (!gameState.hasGameCountdown()) {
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
