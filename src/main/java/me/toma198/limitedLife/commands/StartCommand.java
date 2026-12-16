package me.toma198.limitedLife.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.UUID;

public class StartCommand implements BasicCommand {
    private final Plugin plugin;
    private final BukkitScheduler scheduler;
    private final GameState gameState;

    public StartCommand(BukkitScheduler scheduler, Plugin plugin, GameState gameState) {
        this.scheduler = scheduler;
        this.plugin = plugin;
        this.gameState = gameState;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        int secondsRemaining = 22 * 60 * 60;

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();

            if (!gameState.hasCountdown(playerId)) {
                gameState.addCountdown(playerId, new Countdown(secondsRemaining, playerId));
            }

            Countdown countdown = gameState.getCountdown(playerId);
            scheduler.runTaskTimer(plugin, countdown, 0, 20);
        }
    }
}
