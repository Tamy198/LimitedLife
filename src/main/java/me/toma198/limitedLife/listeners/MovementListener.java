package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class MovementListener implements Listener {
    private final GameState gameState;

    public MovementListener(GameState gameState) {
        this.gameState = gameState;
    }

    @EventHandler
    public void onMoveEvent(PlayerMoveEvent event) {
        // Prevent movement when being infected
        Player player = event.getPlayer();
        if (gameState.getConversionList().contains(player.getUniqueId())
                && player.getVelocity().getY() >= 0) {
            event.setTo(event.getFrom());
            event.setCancelled(true);
        }
    }
}
