package me.toma198.limitedLife.deadlyblocks;

import org.bukkit.Location;

import java.util.UUID;

public class TntPlacer extends ObjectPlacer {
    private final Location location;

    public TntPlacer(UUID placer, Location location) {
        super(placer);
        this.location = location;
    }

    @Override
    public Location getLocation() {
        return location;
    }
}
