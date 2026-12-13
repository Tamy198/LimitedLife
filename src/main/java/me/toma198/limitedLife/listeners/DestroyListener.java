package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.deadlyblocks.DeadlyItemPlacers;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class DestroyListener implements Listener {
    private final DeadlyItemPlacers storage;

    public DestroyListener(DeadlyItemPlacers storage) {
        this.storage = storage;
    }

    @EventHandler
    public void onBlockDestroyed(BlockBreakEvent event) {
        Material material = event.getBlock().getBlockData().getMaterial();

        if (material.toString().equals("TNT")) {
            System.out.println("Should remove tnt: " + event.getBlock().getLocation());
            storage.removeExplosive(event.getBlock());
        } else if (material.toString().equals("POINTED_DRIPSTONE")) {
            System.out.println("Should remove dripstone: " + event.getBlock().getLocation());
            storage.removeDripstone(event.getBlock());
        }
    }

    @EventHandler
    public void onTntMinecartBroken(EntityDamageByEntityEvent event) {
        if (event.getEntityType().equals(EntityType.TNT_MINECART)) {
            if (event.getEntity().isDead()) {
                storage.removeExplosive(event.getEntity());
            }
        }
    }
}
