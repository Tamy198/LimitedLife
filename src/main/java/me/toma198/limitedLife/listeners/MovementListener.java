package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class MovementListener implements Listener {
    // When jumping from ground, the player will have some negative velocity when landing
    private static final double POSSIBLE_FALLING_THRESHOLD = -0.1;

    private final GameState gameState;

    public MovementListener(GameState gameState) {
        this.gameState = gameState;
    }

    @EventHandler
    public void onMoveEvent(PlayerMoveEvent event) {
        // Prevent movement when being converted
        Player player = event.getPlayer();
        if (gameState.getConversionList().contains(player.getUniqueId())
                && player.getVelocity().getY() >= POSSIBLE_FALLING_THRESHOLD) {
            event.setTo(event.getFrom());
            event.setCancelled(true);
        }
    }
}
