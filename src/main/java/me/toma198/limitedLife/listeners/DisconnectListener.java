package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public class DisconnectListener implements Listener {
    private final GameState gameState;
    private final Plugin plugin;

    public DisconnectListener(GameState gameState, Plugin plugin) {
        this.gameState = gameState;
        this.plugin = plugin;
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PersistentDataContainer dataContainer = player.getPersistentDataContainer();

        NamespacedKey namespacedKey = new NamespacedKey(plugin, "time");
        dataContainer.set(new NamespacedKey(plugin, "time"), PersistentDataType.INTEGER,
                gameState.getCountdown(player.getUniqueId()).getSecondsRemaining());
    }
}
