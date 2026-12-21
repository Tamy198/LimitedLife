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
    private final NamespacedKey timeKey;

    public DisconnectListener(GameState gameState, NamespacedKey timeKey) {
        this.gameState = gameState;
        this.timeKey = timeKey;
    }

    @EventHandler
    public void onDisconnect(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PersistentDataContainer pdc = player.getPersistentDataContainer();
        int time = gameState.getCountdown(player.getUniqueId()).getSecondsRemaining();

        pdc.set(timeKey, PersistentDataType.INTEGER, time);
        gameState.addDisconnect(player, time - gameState.getGameTimer());
    }
}
