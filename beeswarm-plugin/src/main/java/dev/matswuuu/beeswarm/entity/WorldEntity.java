package dev.matswuuu.beeswarm.entity;

import net.minecraft.server.v1_12_R1.Entity;
import org.bukkit.Location;

import java.util.UUID;

public interface WorldEntity<T extends Entity> {

    T createEntity(Location spawnLocation, UUID ownerId);

    void spawnEntity(Location spawnLocation);

}
