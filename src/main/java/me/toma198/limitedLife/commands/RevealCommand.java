package me.toma198.limitedLife.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.toma198.limitedLife.GameState;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class RevealCommand implements BasicCommand {
    private final GameState gameState;

    public RevealCommand(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player)) {
            source.getSender().sendMessage(
                    Component.text("Only players can send commands"));
            return;
        }

        Audience audience = Audience.audience(Bukkit.getOnlinePlayers());

        List<UUID> boogeymen = gameState.getBoogeymen();

        String reveal = "The " +
                (boogeymen.size() > 1 ? "boogeymen are: " : "boogeyman is: ");
        StringBuilder revealMessage = new StringBuilder(reveal);
        for (UUID boogeyman : boogeymen) {
            revealMessage.append(Bukkit.getPlayer(boogeyman).getName());
            revealMessage.append(", ");
        }

        // Removes comma at the end of the list
        if (revealMessage.lastIndexOf(",") != -1) {
            revealMessage.deleteCharAt(revealMessage.lastIndexOf(","));
        }

        audience.sendMessage(Component.text(revealMessage.toString()).color(NamedTextColor.RED));
    }
}
