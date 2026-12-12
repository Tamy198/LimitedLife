package me.toma198.limitedLife.listeners;

import me.toma198.limitedLife.deadlyblocks.BlockPlacer;
import me.toma198.limitedLife.deadlyblocks.DeadlyItemPlacers;
import me.toma198.limitedLife.deadlyblocks.EntityPlacer;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPlaceEvent;

import java.util.UUID;

public class PlacementListener implements Listener {
    private final DeadlyItemPlacers storage;

    public PlacementListener(DeadlyItemPlacers storage) {
        this.storage = storage;
    }

    @EventHandler
    public void onBlockPlaced(BlockPlaceEvent event) {
        Block block = event.getBlock();
        Material material = block.getBlockData().getMaterial();

        System.out.println("Material: " + material);

        UUID placer = event.getPlayer().getUniqueId();

        if (material.toString().equals("TNT")) {
            BlockPlacer blockPlacer = new BlockPlacer(block, placer);
            System.out.println("Placed tnt");
            storage.addTnt(blockPlacer);
        } else if (material.toString().equals("POINTED_DRIPSTONE")) {
            storage.addDripstone(new BlockPlacer(block, placer));
        }
    }

    @EventHandler
    public void onTntMinecartPlacement(EntityPlaceEvent event) {
        Entity entity = event.getEntity();

        EntityPlacer entityPlacer = new EntityPlacer(entity, event.getPlayer().getUniqueId());
        if (entity.getType().equals(EntityType.TNT_MINECART)) {
            storage.addTntMinecart(entityPlacer);
        }

        for (EntityPlacer e : storage.getTntMinecartPlaced()) {
            System.out.println(e);
        }
    }
}
