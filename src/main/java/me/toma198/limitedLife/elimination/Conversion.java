package me.toma198.limitedLife.elimination;

import me.toma198.limitedLife.GameState;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class Conversion {
    // TODO: rmb to turn back to 5 minutes
    // In seconds
    private static final int CONVERSION_DURATION = 15;
    private static final int TICKS_PER_SECOND = 20;

    private final GameState gameState;

    public Conversion(GameState gameState) {
        this.gameState = gameState;
    }

    public void conversion(UUID playerId, Plugin plugin) {
        Player player = Bukkit.getPlayer(playerId);

        // During the conversion to rogue agent, the player will be invincible and immobile
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,
                    TICKS_PER_SECOND * CONVERSION_DURATION,
                    255, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,
                    TICKS_PER_SECOND * CONVERSION_DURATION,
                    255, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION,
                    TICKS_PER_SECOND * CONVERSION_DURATION,
                    255, true, true));
        }, 1L);

        player.playSound(player.getLocation(), Sound.ENTITY_CREAKING_FREEZE, 1000f, 1f);
        player.setFreezeTicks(player.getMaxFreezeTicks());
        freezing(player, plugin);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            player.removePotionEffect(PotionEffectType.SLOWNESS);
            player.removePotionEffect(PotionEffectType.RESISTANCE);
            player.removePotionEffect(PotionEffectType.REGENERATION);

            gameState.cancelConversion(playerId);
        }, TICKS_PER_SECOND * CONVERSION_DURATION);
    }

    private void freezing(Player player, Plugin plugin) {
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                player.setFreezeTicks(player.getMaxFreezeTicks());
                player.playSound(player.getLocation(), Sound.ENTITY_CREAKING_FREEZE,
                        10000f, 1f);

                ticks++;
                if (ticks >= TICKS_PER_SECOND * CONVERSION_DURATION) {
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
