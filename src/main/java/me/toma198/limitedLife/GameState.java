package me.toma198.limitedLife;

import me.toma198.limitedLife.clock.Countdown;
import me.toma198.limitedLife.elimination.Conversion;
import me.toma198.limitedLife.elimination.ConversionObserver;
import org.bukkit.plugin.Plugin;

import java.util.*;

public class GameState implements ConversionObserver {
    // TODO: does this class break encapsulation?
    private final Plugin plugin;

    private final Set<UUID> conversionList;

    // Map the players to their countdown so we can get O(1) lookup
    // whilst maintaining some amount of encapsulation
    private final Map<UUID, Countdown> countdowns;

    public GameState(Plugin plugin) {
        this.plugin = plugin;

        conversionList = new HashSet<>();
        countdowns = new HashMap<>();
    }

    public Set<UUID> getConversionList() {
        return new HashSet<>(conversionList);
    }

    public Countdown getCountdown(UUID playerId) {
        return countdowns.get(playerId);
    }

    @Override
    public void convert(UUID playerId) {
        conversionList.add(playerId);
        new Conversion(this).conversion(playerId, plugin);
    }

    public void cancelConversion(UUID playerId) {
        conversionList.remove(playerId);
    }

    public void addCountdown(UUID playerId, Countdown countdown) {
        countdown.addObserver(this);
        countdowns.put(playerId, countdown);
    }
}
