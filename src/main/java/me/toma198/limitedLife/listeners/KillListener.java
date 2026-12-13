package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.GameState;
import me.toma198.limitedLife.clock.Countdown;
import me.toma198.limitedLife.deadlyblocks.DeadlyItemPlacers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class KillListener implements Listener {
    private final GameState gameState;
    private final DeadlyItemPlacers storage;

    public KillListener(GameState gameState, DeadlyItemPlacers storage) {
        this.gameState = gameState;
        this.storage = storage;
    }

    @EventHandler
    public void onDamageEvent(EntityDamageByEntityEvent event) {
        // Exit if listener picks up tnt minecart as the event entity to avoid erroneous null
        // behaviour with victim.getHealth() or the countdowns aren't running
        if (!event.getEntity().getType().equals(EntityType.PLAYER)
                || gameState.isCountdownEmpty()) {
            return;
        }

        Entity attacker = event.getDamager();
        Player victim = Bukkit.getPlayer(event.getEntity().getUniqueId());

        boolean victimDeath = (victim.getHealth() - event.getDamage()) <= 0;

        List<UUID> responsiblePlayers = new ArrayList<>();
        if (attacker.getType().equals(EntityType.TNT_MINECART)) {
            responsiblePlayers = storage.responsibleForTntMinecart(attacker);
        } else if (attacker.getType().equals(EntityType.TNT)) {
            responsiblePlayers = storage.responsibleForTnt(attacker);
        }

        boolean boogeykill = false;
        if (victimDeath && !responsiblePlayers.isEmpty()) {
            for (UUID responsiblePlayer : responsiblePlayers) {
                // Player shouldn't get credit for their own death including removing boogey
                // responsibilities
                if (Bukkit.getPlayer(responsiblePlayer).equals(victim)) {
                    continue;
                }

                // Attacker will not yet be registered for the kill
                Countdown attackerCountdown = gameState.getCountdown(responsiblePlayer);
                attackerCountdown.addTime(0, 30);

                if (gameState.getBoogeymen().contains(responsiblePlayer)) {
                    // Additional time for boogeyman and remove from boogeyman duties
                    attackerCountdown.addTime(0, 30);
                    gameState.removeBoogeyman(responsiblePlayer);
                    boogeykill = true;
                }
            }
        }

        if (boogeykill) {
            // We add one hour to the hour already be removed from the victim in the DeathListener
            // class
            Countdown deadPlayerCountdown = gameState.getCountdown(victim.getUniqueId());
            deadPlayerCountdown.removeTime(1);
        }
    }
}
