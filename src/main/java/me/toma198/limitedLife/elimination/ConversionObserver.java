package me.toma198.limitedLife.elimination;

import java.util.UUID;

public interface ConversionObserver {
    // To decouple GameState from Countdown
    void convert(UUID playerId);
}
