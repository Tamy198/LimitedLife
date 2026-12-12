package me.toma198.limitedLife.deadlyblocks;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.util.UUID;

public class EntityPlacer extends ObjectPlacer {
    // Track the entity responsible for placing a particular entity for placeable entities
    // like tnt minecarts
    private final Entity entity;

    public EntityPlacer(Entity entity, UUID placer) {
        super(placer);
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    public Location getLocation() {
        return entity.getLocation();
    }

    @Override
    public String toString() {
        return "Entity " + entity + " placed by " + getPlacer();
    }

    @Override
    public boolean equals(Object obj) {
        if (entity == obj) return true;
        if (obj == null) return false;
        if (entity.getClass() != obj.getClass()) return false;
        Entity entity = (Entity) obj;

        return this.entity.getLocation().equals(entity.getLocation());
    }
}
