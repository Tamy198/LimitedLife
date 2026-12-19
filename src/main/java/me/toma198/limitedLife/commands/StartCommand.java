package me.toma198.limitedLife.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import me.toma198.limitedLife.clock.GameCountdown;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.UUID;

public class StartCommand {
    private static int timesExexcuted = 0;

    private static final int SECONDS_PER_HOUR = 3600;

    public static LiteralCommandNode<CommandSourceStack> create(BukkitScheduler scheduler,
                                                                Plugin plugin,
                                                                GameState gameState) {
        return Commands.literal("start")
                .then(Commands.argument("hours", DoubleArgumentType.doubleArg(0))
                // give the player their time, even if the game hasn't stated yet
                .executes(context -> {
                    return setTime(context, gameState,
                            DoubleArgumentType.getDouble(context, "hours"), scheduler, plugin);
                })).build();
    }

    private static int setTime(CommandContext<CommandSourceStack> context, GameState gameState,
                               double hours, BukkitScheduler scheduler, Plugin plugin) {
        if (!(context.getSource().getExecutor() instanceof Player)) {
            context.getSource().getSender().sendMessage(
                    Component.text("Only players can send commands"));
            return Command.SINGLE_SUCCESS;
        }

        timesExexcuted++;

        int secondsRemaining = (int) (hours * SECONDS_PER_HOUR);

        int playersWithoutCountdown = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();

            if (!gameState.hasCountdown(playerId)) {
                playersWithoutCountdown++;

                Countdown countdown = new Countdown(secondsRemaining, playerId);
                gameState.addCountdown(playerId, countdown);

                scheduler.runTaskTimer(plugin, countdown, 0, 20);
            }
        }

        // Unpause offline players as well
        for (Countdown countdown : gameState.getCountdowns()) {
            countdown.unpause();
        }

        // Register the game's timer to track how long the session has lasted
        if (playersWithoutCountdown > 0 || timesExexcuted == 1) {
            // but only if every player lacks a timer or the session has yet to start
            GameCountdown gameCountdown = new GameCountdown(secondsRemaining);
            gameState.setGameCountdown(gameCountdown);

            scheduler.runTaskTimer(plugin, gameCountdown, 0, 20);
            return Command.SINGLE_SUCCESS;
        }

        gameState.unpauseGameCountdown();
        return Command.SINGLE_SUCCESS;
    }
}
