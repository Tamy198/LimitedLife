package me.toma198.limitedLife.clock;

import org.bukkit.scheduler.BukkitTask;

import java.util.function.Consumer;

public class GameCountdown implements Consumer<BukkitTask> {
    private int secondsRemaining;

    private boolean isPaused = false;

    public GameCountdown(int seconds) {
        secondsRemaining = seconds;
    }

    public int getSecondsRemaining() {
        return secondsRemaining;
    }

    public boolean countdownIsPaused() {
        return isPaused;
    }

    public void pause() {
        isPaused = true;
    }

    public void unpause() {
        isPaused = false;
    }

    @Override
    public void accept(BukkitTask task) {
        if (!isPaused) {
            secondsRemaining--;
        }
    }
}
