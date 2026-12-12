package me.toma198.limitedLife.listeners;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import me.toma198.limitedLife.GameState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class JumpListener implements Listener {
    private final GameState gameState;

    public JumpListener(GameState gameState) {
        this.gameState = gameState;
    }

    @EventHandler
    public void onJump(PlayerJumpEvent event) {
        // Prevent movement when being converted
        Player player = event.getPlayer();
        if (gameState.getConversionList().contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
