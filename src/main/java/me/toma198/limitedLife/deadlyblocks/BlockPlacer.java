package me.toma198.limitedLife.deadlyblocks;

import org.bukkit.Location;
import org.bukkit.block.Block;

import java.util.UUID;

public class BlockPlacer extends ObjectPlacer {
    private final Block block;

    public BlockPlacer(Block block, UUID placer) {
        super(placer);
        this.block = block;
    }

    public Block getBlock() {
        return block;
    }

    public Location getLocation() {
        return block.getLocation();
    }

    @Override
    public String toString() {
        return "Block " + block + " placed by " + getPlacer();
    }

    @Override
    public boolean equals(Object obj) {
        if (block == obj) return true;
        if (obj == null) return false;
        if (block.getClass() != obj.getClass()) return false;
        Block block = (Block) obj;

        return this.block.getLocation().equals(block.getLocation());
    }
}
