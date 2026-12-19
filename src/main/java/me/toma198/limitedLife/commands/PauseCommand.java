package me.toma198.limitedLife.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;

public class PauseCommand implements BasicCommand {
    private final GameState gameState;

    public PauseCommand(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        for (Countdown countdown : gameState.getCountdowns()) {
            countdown.pause();
        }

        gameState.pauseGameCountdown();
    }
}
