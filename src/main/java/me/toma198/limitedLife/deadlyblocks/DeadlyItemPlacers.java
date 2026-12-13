package me.toma198.limitedLife.deadlyblocks;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

import java.util.*;

public class DeadlyItemPlacers {
    private static final double CLOSE_PROXIMITY = 0.1;
    // For just letting tnt drop
    private static final double TNT_CLOSE_PROXIMITY = 80;

    // Track all deadly blocks placed by players to track kills by explosives
    private final List<BlockPlacer> tntBlocksPlaced = new ArrayList<>();
    private final List<TntPlacer> tntIgnitions = new ArrayList<>();
    private final List<EntityPlacer> tntMinecartsPlaced = new ArrayList<>();
    private final List<BlockPlacer> dripstonePlaced = new ArrayList<>();

    public List<BlockPlacer> getTntBlocksPlaced() {
        // Return a copy so were not mutating the original list, meaning we should not add/remove
        // to the list outside the class and should only go through the class' method
        return new ArrayList<>(tntBlocksPlaced);
    }

    public List<TntPlacer> getTntIgnitions() {
        return new ArrayList<>(tntIgnitions);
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
    public void addTntEntity(Location location) {
        for (BlockPlacer blockPlacer : tntBlocksPlaced) {
            if (equals(blockPlacer.getBlock().getLocation(), location, false)) {
                tntIgnitions.add(new TntPlacer(blockPlacer.getPlacer(), location));
                tntBlocksPlaced.remove(blockPlacer);
                break;
            }
        }
    }

    public void removeExplosive(Block tnt) {
        // Use index as remove might be erroneous because block changes
        int i = 0;
        for (BlockPlacer blockPlacer : tntBlocksPlaced) {
            if (blockPlacer.equals(tnt)) {
                tntBlocksPlaced.remove(i);
                break;
            }
            i++;
        }
    }

    public void removeExplosive(Entity tntMinecart) {
        int i = 0;
        for (EntityPlacer entityPlacer : tntMinecartsPlaced) {
            if (entityPlacer.equals(tntMinecart)) {
                tntMinecartsPlaced.remove(i);
                break;
            }
            i++;
        }
    }

    public void removeDripstone(Block dripstone) {
        int i = 0;
        for (BlockPlacer blockPlacer : dripstonePlaced) {
            if (blockPlacer.equals(dripstone)) {
                dripstonePlaced.remove(i);
                break;
            }
            i++;
        }
    }

    public List<UUID> responsibleForTntMinecart(Entity tntMinecart) {
        Set<UUID> responsibles = new HashSet<>();
        for (EntityPlacer tntMinecartPlacer : tntMinecartsPlaced) {
            if (tntMinecartPlacer.getEntity().equals(tntMinecart)) {
                responsibles.add(tntMinecartPlacer.getPlacer());
                break;
            }
        }
        return new ArrayList<>(responsibles);
    }

    // Because we can't get the tnt entity from the ignition event, we must trust that this
    // function is called only when the damage comes from tnt
    public List<UUID> responsibleForTnt(Entity tnt) {
        // Create a set so we add duplicate time to players
        Set<UUID> responsibles = new HashSet<>();
        for (TntPlacer tntPlacer : tntIgnitions) {
            // If close enough to ignition location, we count the exploded tnt as equal
            if (tntEquals(tnt.getLocation(), tntPlacer.getLocation())) {
                responsibles.add(tntPlacer.getPlacer());
            }
        }
        return new ArrayList<>(responsibles);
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
        double dist = distance(placedBlock, deathBlock);
        dist -= dripstone ? 1 : 0;
        if (Math.abs(dist) <= CLOSE_PROXIMITY) {
            return true;
        }
        return false;
    }

    private boolean tntEquals(Location primingLocation, Location deathLocation) {
        double dist = distance(primingLocation, deathLocation);
        if (Math.abs(dist) <= TNT_CLOSE_PROXIMITY) {
            return true;
        }
        return false;
    }

    private double distance(Location startingBlock, Location endingBlock) {
        // If, when primed, the primed explosive if within a reasonable close range to where an
        // explosive block was placed, it's very likely they are the same block
        double startingBlockX = startingBlock.getX();
        double startingBlockY = startingBlock.getY();
        double startingBlockZ = startingBlock.getZ();

        double endingBlockX = endingBlock.getX();
        double endingBlockY = endingBlock.getY();
        double endingBlockZ = endingBlock.getZ();

        double absX = Math.pow((startingBlockX - endingBlockX), 2);
        double absY = Math.pow((startingBlockY - endingBlockY), 2);
        double absZ = Math.pow((startingBlockZ - endingBlockZ), 2);

        return Math.sqrt(absX + absY + absZ);
    }
}
