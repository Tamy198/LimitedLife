package me.toma198.limitedLife.name;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.scoreboard.Team;

public class NameTag {
    public static void setNameTagColour() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();

        Scoreboard scoreboard = manager.getMainScoreboard();

        scoreboard.registerNewObjective("name_tag_colouring", Criteria.TRIGGER, Component.text(""));

        // Find or create a team for each colour
        Team purple = scoreboard.getTeam("purple");
        if (purple == null) {
            purple = scoreboard.registerNewTeam("purple");
        }
    }
}
