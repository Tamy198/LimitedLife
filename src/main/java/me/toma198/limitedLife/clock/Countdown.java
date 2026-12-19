package me.toma198.limitedLife.clock;

import me.toma198.limitedLife.elimination.ConversionObserver;
import me.toma198.limitedLife.name.NameTag;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class Countdown implements Consumer<BukkitTask> {
    private final static int SECONDS_PER_HOUR = 3600;
    private final static int MINUTES_PER_HOUR = 60;
    private final static int SECONDS_PER_MINUTE = 60;

    private final static int RED_HOURS = 8;
    private final static int YELLOW_HOURS = 16;

    private final List<ConversionObserver> conversionObservers = new ArrayList<>();

    private int secondsRemaining;
    private final UUID playerId;

    private NamedTextColor colour = NamedTextColor.WHITE;

    private boolean isPaused = false;

    private BukkitTask task;

    public Countdown(int seconds, UUID playerId) {
        // Must start with seconds remaining
        this.secondsRemaining = seconds;
        this.playerId = playerId;
        updateColour();
    }

    public void addObserver(ConversionObserver o) {
        conversionObservers.add(o);
    }

    public void notifyObservers() {
        for (ConversionObserver obv : conversionObservers) {
            obv.convert(playerId);
        }
    }

    public int getSecondsRemaining() {
        return secondsRemaining;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public NamedTextColor getColour() {
        return colour;
    }

    public boolean paused() {
        return isPaused;
    }

    public void setSecondsRemaining(int seconds) {
        this.secondsRemaining = seconds;
    }

    public void addTime(int hours) {
        if (!isPaused) {
            secondsRemaining += hours * SECONDS_PER_HOUR;
        }
    }

    public void addTime(int hours, int minutes) {
        if (!isPaused) {
            secondsRemaining += hours * SECONDS_PER_HOUR + minutes * SECONDS_PER_MINUTE;
        }
    }

    public void addTime(int hours, int minutes, int seconds) {
        if (!isPaused) {
            secondsRemaining += hours * SECONDS_PER_HOUR + minutes * SECONDS_PER_MINUTE + seconds;
        }
    }

    public void removeTime(int hours) {
        if (!isPaused) {
            secondsRemaining -= hours * SECONDS_PER_HOUR;
        }
    }

    public void removeTime(int hours, int minutes) {
        if (!isPaused) {
            secondsRemaining -= hours * SECONDS_PER_HOUR + minutes * SECONDS_PER_MINUTE;
        }
    }

    public void removeTime(int hours, int minutes, int seconds) {
        if (!isPaused) {
            secondsRemaining -= hours * SECONDS_PER_HOUR + minutes * SECONDS_PER_MINUTE + seconds;
        }
    }

    public void pause() {
        isPaused = true;
    }

    public void unpause() {
        isPaused = false;
    }

    public void cancelCountdown() {
        // Do not try to cancel if the timer has never been started
        if (!(task == null)) {
            task.cancel();
        }
    }

    @Override
    public void accept(BukkitTask task) {
        this.task = task;

        if (Bukkit.getPlayer(playerId) == null) {
            updates();

            // To protect against error when the player leaves the server
            return;
        }

        updates();

        Audience audience = Audience.audience(Bukkit.getPlayer(playerId));

        String timer = timerFormattedString(secondsRemaining);
        audience.sendActionBar(Component.text(timer).color(colour));

        if (secondsRemaining <= 0) {
            notifyObservers();
            task.cancel();
        }
    }

    private void updates() {
        if (!isPaused) {
            secondsRemaining--;
            updateColour();
        }
    }

    private void updateColour() {
        NamedTextColor prevColour = colour;

        if (secondsRemaining <= 0) {
            colour = NamedTextColor.GRAY;
        } else if (secondsRemaining <= RED_HOURS * SECONDS_PER_HOUR) {
            colour = NamedTextColor.RED;
        } else if (secondsRemaining <= YELLOW_HOURS * SECONDS_PER_HOUR) {
            colour = NamedTextColor.YELLOW;
        } else {
            colour = NamedTextColor.DARK_PURPLE;
        }

        if (!prevColour.equals(colour)) {
            // Update name colour upon colour change
            NameTag.setNameTagColour(Bukkit.getPlayer(playerId), colour);
        }
    }

    private String timerFormattedString(int secondsRemaining) {
        int hours = secondsRemaining / SECONDS_PER_HOUR;
        int minutes = secondsRemaining / SECONDS_PER_MINUTE % MINUTES_PER_HOUR;
        int seconds = secondsRemaining % SECONDS_PER_MINUTE;

        return zeroPadding(hours) + ":" + zeroPadding(minutes) + ":" + zeroPadding(seconds);
    }

    private String zeroPadding(int time) {
        return (time < 10 ? "0" + time : Integer.toString(time));
    }
}