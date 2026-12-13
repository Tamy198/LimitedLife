package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import me.toma198.limitedLife.deadlyblocks.DeadlyItemPlacers;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.UUID;

public class DeathListener implements Listener {
    private final GameState gameState;
    private final DeadlyItemPlacers storage;

    public DeathListener(GameState gameState, DeadlyItemPlacers storage) {
        this.gameState = gameState;
        this.storage = storage;
    }

    // Words associated with player killing another player
    String[] PLAYER_KILL_WORDS = {
            " by ",
            " fighting ",
            " showed ",
            " escape ",
            " as ",
            " to ",
            " of ",
            " hurt "
    };

    // Bug if a player contains these words in their name
    String[] NAMED_ITEM_KILL_WORDS = {
            " using ",
            " with ",
            " wielding "
    };

    @EventHandler
    public void onDeathEvent(PlayerDeathEvent event) {
        if (gameState.isCountdownEmpty()) {
            return;
        }

        // Subtract time from dead player
        UUID deadPlayerId = event.getPlayer().getUniqueId();
        Countdown deadPlayerCountdown = gameState.getCountdown(deadPlayerId);
        deadPlayerCountdown.removeTime(1);

        String deathMessage =
                PlainTextComponentSerializer.plainText().serialize(event.deathMessage());

        // Parse the attacker's (if any) name from the death message to see if killed by infected
        String attacker = "";
        for (String killWord : PLAYER_KILL_WORDS) {
            if (deathMessage.contains(killWord)) {
                attacker = deathMessage.substring(deathMessage.indexOf(killWord));

                boolean usedNamedItem = false;
                for (String itemKillWord : NAMED_ITEM_KILL_WORDS) {
                    if (attacker.contains(itemKillWord)) {
                        attacker = attacker.substring(killWord.length(),
                                attacker.indexOf(itemKillWord)).strip();
                        usedNamedItem = true;
                        break;
                    }
                }

                if (!usedNamedItem) {
                    attacker = attacker.substring(killWord.length());
                }
                break;
            }
        }

        // Dripstone trap with no attacker in death message
        UUID responsiblePlayer = null;
        if (attacker.isEmpty() && deathMessage.contains("stalagmite")) {
            responsiblePlayer =
                    storage.responsibleForDripstone(event.getEntity().getLocation());
            attacker = Bukkit.getPlayer(responsiblePlayer).getName();
        }

        // If attacker is not the player who died
        if (!attacker.isEmpty() && !deadPlayerId.equals(responsiblePlayer)) {
            try {
                // they gain time
                UUID attackerId = Bukkit.getPlayer(attacker).getUniqueId();
                Countdown attackerCountdown = gameState.getCountdown(attackerId);
                attackerCountdown.addTime(0, 30);

                if (gameState.getBoogeymen().contains(attackerId)) {
                    // Add an addition 30 minutes
                    attackerCountdown.addTime(0, 30);
                    gameState.removeBoogeyman(attackerId);

                    // Subtract additional 1 hour from dead player
                    deadPlayerCountdown.removeTime(1);
                }
            } catch (NullPointerException e) {
                System.out.println("Attacker is null");
            }
        }
    }
}
