package me.toma198.limitedLife.commands;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import net.kyori.adventure.text.Component;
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
        if (!(source.getExecutor() instanceof Player)) {
            source.getSender().sendMessage(
                    Component.text("Only players can send commands"));
            return;
        }

        int secondsRemaining = 19 * 60 * 60;

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();
            System.out.println("Id: " + playerId);

            if (!gameState.hasCountdown(playerId)) {
                System.out.println("Doesn't have countdown");
                Countdown countdown = new Countdown(secondsRemaining, playerId);
                gameState.addCountdown(playerId, countdown);

                scheduler.runTaskTimer(plugin, countdown, 0, 20);
                continue;
            }

            // We want to keep the timer running when players leave so that when they rejoin, we
            // can get that timer's countdown time, cancel that task (as it's no longer showing) and
            // replace it in the game state so we don't have multiple countdowns
            Countdown newCountdown = new Countdown(
                    gameState.getCountdown(playerId).getSecondsRemaining(), playerId);
            System.out.println("Seconds: " + gameState.getCountdown(playerId).getSecondsRemaining());

            // Cancel the task after we know a task has been assigned
            Countdown oldCountdown = gameState.getCountdown(playerId);
            oldCountdown.cancelCountdown();

            gameState.addCountdown(playerId, newCountdown);

            scheduler.runTaskTimer(plugin, newCountdown, 0, 20);
        }
    }
}
