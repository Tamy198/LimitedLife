package me.toma198.limitedLife.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.toma198.limitedLife.GameState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.time.Duration;
import java.util.*;

public class BoogeymanCommand implements BasicCommand {
    private final Plugin plugin;
    private final GameState gameState;

    public BoogeymanCommand(Plugin plugin, GameState gameState) {
        this.plugin = plugin;
        this.gameState = gameState;
    }

    @Override
    public void execute(CommandSourceStack source, String[] args) {
        if (!(source.getExecutor() instanceof Player)) {
            source.getSender().sendMessage(Component.text("Only players can send commands"));
            return;
        }

        revealRole();
    }

    public void revealRole() {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        Collections.shuffle(players);

        // Randomly pick boogeyman
        int n = players.size();

        int boogeymenCount = Math.min(randomSelection(), n);
        if (boogeymenCount == 1) {
            boogeymenCount = 2;
        }

        List<Player> boogeymen = new ArrayList<>(players.subList(0, boogeymenCount));
        gameState.addBoogeymen(boogeymen.stream()
                .map(Entity::getUniqueId)
                .toList());

        List<Player> innocentList;
        if (players.size() > 2) {
            innocentList = players.subList(boogeymenCount, players.size());
        } else {
            innocentList = new ArrayList<>();
        }

        TextComponent threeSecondCountDown = Component.text(3).color(NamedTextColor.GOLD);
        TextComponent twoSecondCountDown = Component.text(2).color(NamedTextColor.GOLD);
        TextComponent oneSecondCountDown = Component.text(1).color(NamedTextColor.GOLD);

        // Countdown and boogeyman reveal
        printTitle(threeSecondCountDown, players);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            printTitle(twoSecondCountDown, players);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                printTitle(oneSecondCountDown, players);

                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    // Inform boogeymen of their dubiousness
                    printTitle(Component.text("You are the BOOGEY")
                            .color(NamedTextColor.RED), boogeymen);
                    for (Player player : boogeymen) {
                        player.sendMessage(Component.text("You are the boogeyman")
                                .color(NamedTextColor.RED));
                        player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 1000f, 1f);
                    }

                    // Inform innocents of their innocence
                    printTitle(Component.text("You are NOT the boogeyman:)")
                            .color(NamedTextColor.GREEN), innocentList);
                    for (Player player : innocentList) {
                        player.sendMessage(Component.text("You are NOT the boogeyman")
                                .color(NamedTextColor.GREEN));
                        player.playSound(player.getLocation(), Sound.ITEM_GOAT_HORN_SOUND_0,
                                1000f, 1f);
                    }
                }, 40L); // 2+2+2 second
            }, 40L); // 2+2 second delay
        }, 40L); // 2 second delay

        // Construct reveal message now in case player's leave
        String reveal = "The " +
                (boogeymen.size() > 1 ? "boogeymen are: " : "boogeyman is: ");
        StringBuilder revealMessage = new StringBuilder(reveal);
        for (UUID boogeyman : boogeymen.stream().map(Entity::getUniqueId).toList()) {
            if (!(Bukkit.getPlayer(boogeyman) == null)) {
                revealMessage.append(Bukkit.getPlayer(boogeyman).getName());
                revealMessage.append(", ");
            }
        }

        // Removes comma at the end of the list
        if (revealMessage.lastIndexOf(",") != -1) {
            revealMessage.deleteCharAt(revealMessage.lastIndexOf(","));
        }

        gameState.setBoogeymanRevealMessage(revealMessage.toString());
    }

    private int randomSelection() {
        int x = 1;
        Random random = new Random();

        while (random.nextDouble() < 0.5) {
            x++;
        }
        return x;
    }

    // Send role information to players
    private void printTitle(TextComponent message, List<Player> playerList) {
        for (Player player : playerList) {
            final Title.Times times = Title.Times.times(Duration.ofMillis(100), Duration.ofMillis(1600),
                    Duration.ofMillis(200));
            final Title title = Title.title(message, Component.empty(), times);

            player.showTitle(title);

            player.playSound(player.getLocation(), Sound.BLOCK_AMETHYST_CLUSTER_BREAK, 10000f, 1f);
            player.playSound(player.getLocation(), Sound.ENTITY_CREEPER_PRIMED, 10000f, 1f);
        }
    }
}
