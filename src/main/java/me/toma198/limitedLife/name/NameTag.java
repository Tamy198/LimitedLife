package me.toma198.limitedLife.name;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class NameTag {
    public static void setNameTagColour(Player player, NamedTextColor colour) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        // Find or create a team for the respective colours
        Team team = scoreboard.getTeam(colour.name());
        if (team == null) {
            team = scoreboard.registerNewTeam(colour.name());

            // Set the team's colour
            team.color(colour);
        }

        team.addEntry(player.getName());

        // Make sure the player sees the updated scoreboard
        player.setScoreboard(scoreboard);
    }
}
