package me.toma198.limitedLife.deadlyblocks;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DeadlyItemPlacers {
    private static final double CLOSE_PROXIMITY = 0.1;
    private static final double TNT_CLOSE_PROXIMITY = 5;

    // Track all deadly blocks placed by players to track kills by explosives
    private final List<BlockPlacer> tntBlocksPlaced = new ArrayList<>();
    private final List<EntityPlacer> tntEntities = new ArrayList<>();
    private final List<EntityPlacer> tntMinecartsPlaced = new ArrayList<>();
    private final List<BlockPlacer> dripstonePlaced = new ArrayList<>();

    public List<BlockPlacer> getTntBlocksPlaced() {
        // Return a copy so were not mutating the original list, meaning we should not add/remove
        // to the list outside the class and should only go through the class' method
        return new ArrayList<>(tntBlocksPlaced);
    }

    public List<EntityPlacer> getTntEntities() {
        return new ArrayList<>(tntEntities);
    }

    public List<EntityPlacer> getTntMinecartPlaced() {
        return new ArrayList<>(tntMinecartsPlaced);
    }

    public List<BlockPlacer> getDripstonePlaced() {
        return new ArrayList<>(dripstonePlaced);
    }

    public void addTnt(BlockPlacer tntPlacer) {
        tntBlocksPlaced.add(tntPlacer);
    }

    public void addTntMinecart(EntityPlacer tntMinecartPlacer) {
        tntMinecartsPlaced.add(tntMinecartPlacer);
    }

    public void addDripstone(BlockPlacer dripstonePlacer) {
        dripstonePlaced.add(dripstonePlacer);
    }

    // Convert a tnt block that is ignited into an entity at the same location the block was placed
    public void addTntEntity(Location location, Entity tnt) {
        System.out.println("Hii0");
        for (BlockPlacer blockPlacer : tntBlocksPlaced) {
            //Bukkit.selectEntities()
            System.out.println("tnt block placed: " + blockPlacer.getBlock());
            System.out.println("tnt block placer: " + blockPlacer.getPlacer());
            System.out.println("tnt block placed location: " + blockPlacer.getLocation());
            System.out.println("ignite location: " + location);
            if (equals(blockPlacer.getBlock().getLocation(), location, false)) {
                System.out.println("Converted tnt to entity");
                tntEntities.add(new EntityPlacer(null, blockPlacer.getPlacer()));
                tntBlocksPlaced.remove(blockPlacer);
                break;
            }
        }
    }

    public void removeExplosive(Block tnt) {
        for (BlockPlacer blockPlacer : tntBlocksPlaced) {
            if (blockPlacer.equals(tnt)) {
                tntBlocksPlaced.remove(blockPlacer);
                break;
            }
        }
    }

    public void removeExplosive(Entity tntMinecart) {
        for (EntityPlacer entityPlacer : tntMinecartsPlaced) {
            if (entityPlacer.equals(tntMinecart)) {
                tntMinecartsPlaced.remove(tntMinecart);
                break;
            }
        }
    }

    public void removeDripstone(Block dripstone) {
        for (BlockPlacer blockPlacer : dripstonePlaced) {
            if (blockPlacer.equals(dripstone)) {
                dripstonePlaced.remove(blockPlacer);
                break;
            }
        }
    }

    public UUID responsibleForTntMinecart(Entity tntMinecart) {
        UUID responsible = null;
        for (EntityPlacer tntMinecartPlacer : tntMinecartsPlaced) {
            if (tntMinecartPlacer.getEntity().equals(tntMinecart)) {
                responsible = tntMinecartPlacer.getPlacer();
            }
        }
        return responsible;
    }

    // Because we can't get the tnt entity from the ignition event, we must trust that this
    // function is called only when the damage comes from tnt
    public UUID responsibleForTnt(Entity tnt) {
        System.out.println("Hi2");
        UUID responsible = null;
        for (EntityPlacer tntPlacer : tntEntities) {
            System.out.println("tnt placed: " + tntPlacer);
            System.out.println("tnt entity: " + tntPlacer.getEntity());
            System.out.println("tnt: " + tnt);
            System.out.println("tnt entity location: " + tntPlacer.getEntity().getLocation());
            System.out.println("tnt location: " + tnt.getLocation());

            if (tntPlacer.getEntity().equals(tnt)) {
                responsible = tntPlacer.getPlacer();
                break;
            }
        }
        return responsible;
    }

    public UUID responsibleForDripstone(Location dripstone) {
        if (dripstone == null) {
            return null;
        }

        UUID responsible = null;
        for (ObjectPlacer dripstonePlacer : dripstonePlaced) {
            if (equals(dripstonePlacer.getLocation(), dripstone, true)) {
                responsible = dripstonePlacer.getPlacer();
            }
        }
        return responsible;
    }

    private boolean equals(Location placedBlock, Location deathBlock, boolean dripstone) {
        // If, when primed, the primed explosive if within a reasonable close range to where an
        // explosive block was placed, it's very likely they are the same block
        double placedBlockX = placedBlock.getX();
        double placedBlockY = placedBlock.getY();
        double placedBlockZ = placedBlock.getZ();

        double deathBlockX = deathBlock.getX();
        double deathBlockY = deathBlock.getY();
        double deathBlockZ = deathBlock.getZ();

        double absX = Math.pow((placedBlockX - deathBlockX), 2);
        double absY = Math.pow((placedBlockY - deathBlockY), 2);
        double absZ = Math.pow((placedBlockZ - deathBlockZ), 2);

        double dist = Math.sqrt(absX + absY + absZ);
        dist -= dripstone ? 1 : 0;

        System.out.println("equals method dist: " + dist);
        if (Math.abs(dist) <= CLOSE_PROXIMITY) {
            return true;
        }
        return false;
    }
}
