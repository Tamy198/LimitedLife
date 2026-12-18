package me.toma198.limitedLife.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class SetTimeCommand {
    private static final int SECONDS_PER_HOUR = 3600;

    public static LiteralCommandNode<CommandSourceStack> create(GameState gameState) {
        // Used to set the time of one player unlike start which tells the timers to start ticking
        return Commands.literal("settime")
                .then(Commands.argument("target", StringArgumentType.word())
                        // Suggest the name of all the players
                        .suggests((context, builder) -> {
                            Bukkit.getOnlinePlayers().stream()
                                    .map(Player::getName)
                                    .filter(str -> str.toLowerCase()
                                            .startsWith(builder.getRemainingLowerCase()))
                                    .forEach(builder::suggest);
                            return builder.buildFuture();
                        })
                    .then(Commands.argument("hours", DoubleArgumentType.doubleArg())
                            // give the player their time, even if the game hasn't stated yet
                            .executes(context -> {
                                return setTime(context, gameState,
                                        StringArgumentType.getString(context, "target"),
                                        DoubleArgumentType.getDouble(context, "hours"));
                            }))
                ).build();
    }

    private static int setTime(CommandContext<CommandSourceStack> context,
                                    GameState gameState, String name, double hours) {
        if (!(context.getSource().getExecutor() instanceof Player)) {
            context.getSource().getSender().sendMessage(
                    Component.text("Only players can send commands"));
            return Command.SINGLE_SUCCESS;
        }

        UUID playerId = Bukkit.getPlayer(name).getUniqueId();

        if (!gameState.hasCountdown(playerId)) {
            gameState.addCountdown(playerId, new Countdown((int) (hours*SECONDS_PER_HOUR), playerId));
            return Command.SINGLE_SUCCESS;
        }

        // If the countdown has already started we need to change it's time without creating a new
        // Countdown object as StartCommand is the one responsible for running the countdown
        Countdown countdown = gameState.getCountdown(playerId);
        countdown.setSecondsRemaining((int) (hours*SECONDS_PER_HOUR));

        return Command.SINGLE_SUCCESS;
    }
}
