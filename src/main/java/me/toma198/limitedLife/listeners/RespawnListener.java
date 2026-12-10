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

    public RespawnListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Location location = player.getLocation();

        // TODO: if player time is out after death, run conversion
        // Delay teleportation to where they died until after the player respawns relative to
        // the client if running conversion
        /*
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.teleport(location);
        }, 1L);
         */
    }
}
