package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.deadlyblocks.DeadlyItemPlacers;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.TNTPrimeEvent;

public class TntIgnitionListener implements Listener {
    private final DeadlyItemPlacers storage;

    public TntIgnitionListener(DeadlyItemPlacers storage) {
        this.storage = storage;
    }

    @EventHandler
    public void onTntIgnition(TNTPrimeEvent event) {
        System.out.println("Tnt ignited!");
        System.out.println("Block: " + event.getBlock().getLocation());
        System.out.println("Entity: " + event.getPrimingEntity());
        System.out.println("Entity Location: " + event.getPrimingEntity().getLocation());
        storage.addTntEntity(event.getBlock().getLocation(), event.getPrimingEntity());
    }
}
