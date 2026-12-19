package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;

public class RespawnListener implements Listener {
    private final Plugin plugin;
    private final GameState gameState;

    public RespawnListener(Plugin plugin, GameState gameState) {
        this.plugin = plugin;
        this.gameState = gameState;
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Location location = player.getLocation();

        // Delay teleportation to where they died until after the player respawns relative to
        // the client if running conversion
        if (gameState.getConversionList().contains(player.getUniqueId())) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                player.teleport(location);
            }, 1L);
        }
    }
}
