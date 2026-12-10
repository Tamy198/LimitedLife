package me.toma198.limitedLife;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class GameState {
    private final Set<UUID> conversionList;

    public GameState() {
        conversionList = new HashSet<>();
    }

    public Set<UUID> getConversionList() {
        return new HashSet<>(conversionList);
    }

    public void convert(UUID playerId) {
        conversionList.add(playerId);
    }

    public void cancelConversion(UUID playerId) {
        conversionList.remove(playerId);
    }
}
