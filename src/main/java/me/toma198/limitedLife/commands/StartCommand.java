package me.toma198.limitedLife.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.util.UUID;

public class StartCommand {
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

        int secondsRemaining = (int) (hours * SECONDS_PER_HOUR);

        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID playerId = player.getUniqueId();

            if (!gameState.hasCountdown(playerId)) {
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

            // Cancel the task after we know a task has been assigned
            Countdown oldCountdown = gameState.getCountdown(playerId);
            oldCountdown.cancelCountdown();

            gameState.addCountdown(playerId, newCountdown);

            scheduler.runTaskTimer(plugin, newCountdown, 0, 20);
        }

        // Unpause offline players as well
        for (Countdown countdown : gameState.getCountdowns()) {
            countdown.unpause();
        }

        return Command.SINGLE_SUCCESS;
    }
}
