package me.toma198.limitedLife.deadlyblocks;

import org.bukkit.Location;

import java.util.UUID;

public abstract class ObjectPlacer {
    private final UUID placer;

    public ObjectPlacer(UUID placer) {
        this.placer = placer;
    }

    public UUID getPlacer() {
        return placer;
    }

    public abstract Location getLocation();
}
