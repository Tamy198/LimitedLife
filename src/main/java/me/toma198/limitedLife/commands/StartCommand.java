package me.toma198.limitedLife.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;

public class StartCommand implements BasicCommand {
    private final static int SECONDS_IN_HOUR = 3600;
    private final static int SECONDS_IN_MINUTE = 60;

    private final static int RED_HOURS = 8;
    private final static int YELLOW_HOURS = 16;

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        int secondsRemaining = 24 * 60 * 60 - 1;

        Audience audience = Audience.audience(Bukkit.getOnlinePlayers());

        String timer = timerFormattedString(secondsRemaining);
        if (secondsRemaining <= RED_HOURS * SECONDS_IN_HOUR) {
            audience.sendActionBar(Component.text(timer).color(NamedTextColor.RED));
        } else if (secondsRemaining <= YELLOW_HOURS * SECONDS_IN_HOUR) {
            audience.sendActionBar(Component.text(timer).color(NamedTextColor.YELLOW));
        } else {
            audience.sendActionBar(Component.text(timer).color(NamedTextColor.GREEN));
        }
    }

    private String timerFormattedString(int secondsRemaining) {
        int hours = secondsRemaining / SECONDS_IN_HOUR;
        int minutes = (secondsRemaining - hours * SECONDS_IN_HOUR) / SECONDS_IN_MINUTE;
        int seconds = secondsRemaining - hours * SECONDS_IN_HOUR - minutes * SECONDS_IN_MINUTE;

        return zeroPadding(hours) + ":" + zeroPadding(minutes) + ":" + zeroPadding(seconds);
    }

    private String zeroPadding(int time) {
        return (time < 10 ? "0" + time : Integer.toString(time));
    }
}
