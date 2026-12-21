package me.toma198.limitedLife;

import me.toma198.limitedLife.clock.Countdown;
import me.toma198.limitedLife.clock.GameCountdown;
import me.toma198.limitedLife.elimination.Conversion;
import me.toma198.limitedLife.elimination.ConversionObserver;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.*;

public class GameState implements ConversionObserver {
    private final Plugin plugin;

    // Store disconnected Player objects (after game start) and time ahead of game clock to
    // appropriately set their time after the session concludes
    private final Map<Player, Integer> disconnectedPlayers;

    private final Set<UUID> boogeymen;
    private String boogeymanReveal = "";

    private final Set<UUID> conversionList;
    private final Set<UUID> out;

    // Map the players to their countdown so we can get O(1) lookup whilst maintaining some amount
    // of encapsulation and duplicate prevention
    private final Map<UUID, Countdown> countdowns;

    private GameCountdown gameCountdown = null;
    private int startingTime;

    public GameState(Plugin plugin) {
        this.plugin = plugin;

        disconnectedPlayers = new HashMap<>();
        boogeymen = new HashSet<>();
        conversionList = new HashSet<>();
        out = new HashSet<>();
        countdowns = new HashMap<>();
    }

    public Map<Player, Integer> getDisconnectedPlayers() {
        return new HashMap<>(disconnectedPlayers);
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

    public String getBoogeymanRevealMessage() {
        return boogeymanReveal;
    }

    public void setGameCountdown(GameCountdown gameCountdown) {
        // Calculate the starting time here to ensure encapsulation and decrease coupling
        this.gameCountdown = gameCountdown;
        this.startingTime = gameCountdown.getSecondsRemaining();
    }

    public void setBoogeymanRevealMessage(String revealMessage) {
        boogeymanReveal = revealMessage;
    }

    public void addDisconnect(Player player, int timeAhead) {
        disconnectedPlayers.put(player, timeAhead);
    }

    public void removeDisconnect(Player player) {
        disconnectedPlayers.remove(player);
    }

    public boolean isInDisconnects(Player player) {
        return disconnectedPlayers.containsKey(player);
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

    public boolean gameCountdownIsPaused() {
        return gameCountdown.countdownIsPaused();
    }

    public void pauseGameCountdown() {
        gameCountdown.pause();
    }

    public void unpauseGameCountdown() {
        gameCountdown.unpause();
    }

    public void addToOut(UUID playerId) {
        out.add(playerId);
    }

    public void removeFromOut(UUID playerId) {
        out.remove(playerId);
    }

    public boolean isOut(UUID playerId) {
        return out.contains(playerId);
    }
}
