package me.toma198.limitedLife.clock;

import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.elimination.Conversion;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.UUID;
import java.util.function.Consumer;

public class Countdown implements Consumer<BukkitTask> {
    private final static int SECONDS_IN_HOUR = 3600;
    private final static int MINUTES_IN_HOUR = 60;
    private final static int SECONDS_IN_MINUTE = 60;

    private final static int RED_HOURS = 8;
    private final static int YELLOW_HOURS = 16;

    private final Plugin plugin;

    private final GameState gameState;

    private int secondsRemaining;
    private final UUID playerId;

    public Countdown(int seconds, UUID playerId, Plugin plugin, GameState gameState) {
        this.secondsRemaining = seconds;
        this.playerId = playerId;
        this.plugin = plugin;
        this.gameState = gameState;
    }

    public int getSecondsRemaining() {
        return secondsRemaining;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setSecondsRemaining(int seconds) {
        this.secondsRemaining = seconds;
    }

    @Override
    public void accept(BukkitTask task) {
        if (Bukkit.getPlayer(playerId) == null) {
            System.out.println("player id is: " + playerId);
            System.out.println("player is null");
        }

        secondsRemaining--;

        Audience audience = Audience.audience(Bukkit.getPlayer(playerId));

        String timer = timerFormattedString(secondsRemaining);
        if (secondsRemaining <= RED_HOURS * SECONDS_IN_HOUR) {
            audience.sendActionBar(Component.text(timer).color(NamedTextColor.RED));
        } else if (secondsRemaining <= YELLOW_HOURS * SECONDS_IN_HOUR) {
            audience.sendActionBar(Component.text(timer).color(NamedTextColor.YELLOW));
        } else {
            audience.sendActionBar(Component.text(timer).color(NamedTextColor.DARK_PURPLE));
        }

        if (secondsRemaining <= 0) {
            task.cancel();

            gameState.convert(playerId);
            new Conversion(gameState).conversion(playerId, plugin);
        }
    }

    private String timerFormattedString(int secondsRemaining) {
        int hours = secondsRemaining / SECONDS_IN_HOUR;
        int minutes = secondsRemaining / SECONDS_IN_MINUTE % MINUTES_IN_HOUR;
        int seconds = secondsRemaining % SECONDS_IN_MINUTE;

        return zeroPadding(hours) + ":" + zeroPadding(minutes) + ":" + zeroPadding(seconds);
    }

    private String zeroPadding(int time) {
        return (time < 10 ? "0" + time : Integer.toString(time));
    }
}