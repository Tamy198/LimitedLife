package me.toma198.limitedLife;

import me.toma198.limitedLife.clock.Countdown;
import me.toma198.limitedLife.clock.GameCountdown;
import me.toma198.limitedLife.elimination.Conversion;
import me.toma198.limitedLife.elimination.ConversionObserver;
import org.bukkit.plugin.Plugin;

import java.util.*;

public class GameState implements ConversionObserver {
    private final Plugin plugin;

    private final Set<UUID> boogeymen;

    private final Set<UUID> conversionList;

    // Map the players to their countdown so we can get O(1) lookup whilst maintaining some amount
    // of encapsulation and duplicate prevention
    private final Map<UUID, Countdown> countdowns;

    private GameCountdown gameCountdown = null;
    private int startingTime;

    public GameState(Plugin plugin) {
        this.plugin = plugin;

        boogeymen = new HashSet<>();
        conversionList = new HashSet<>();
        countdowns = new HashMap<>();
    }

    public List<UUID> getBoogeymen() {
        return new ArrayList<>(boogeymen);
    }

    public Set<UUID> getConversionList() {
        return new HashSet<>(conversionList);
    }

    public Countdown getCountdown(UUID playerId) {
        return countdowns.get(playerId);
    }

    public List<Countdown> getCountdowns() {
        return new ArrayList<>(countdowns.values());
    }

    public int getGameTimer() {
        return gameCountdown.getSecondsRemaining();
    }

    public int getSessionDuration() {
        if (gameCountdown == null) {
            return 0;
        }
        return startingTime - gameCountdown.getSecondsRemaining();
    }

    public void setGameCountdown(GameCountdown gameCountdown) {
        // Calculate the starting time here to ensure encapsulation and decrease coupling
        this.gameCountdown = gameCountdown;
        this.startingTime = gameCountdown.getSecondsRemaining();
    }

    public void addBoogeymen(Collection<UUID> boogeymen) {
        this.boogeymen.clear();
        this.boogeymen.addAll(boogeymen);
    }

    public void removeBoogeyman(UUID boogeyman) {
        if (!boogeymen.contains(boogeyman)) {
            return;
        }
        boogeymen.remove(boogeyman);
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

    public boolean isCountdownEmpty() {
        return countdowns.isEmpty();
    }

    public boolean hasCountdown(UUID playerId) {
        return countdowns.containsKey(playerId);
    }

    public boolean hasGameCountdown() {
        return !(gameCountdown == null);
    }

    public void pauseGameCountdown() {
        gameCountdown.pause();
    }

    public void unpauseGameCountdown() {
        gameCountdown.unpause();
    }
}
