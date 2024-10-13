package dev.matswuuu.beeswarm.entity;

import net.minecraft.server.v1_12_R1.Entity;
import org.bukkit.Location;

public interface WorldEntity<T extends Entity> {

    T createEntity(Location spawnLocation);

    void spawnEntity(Location spawnLocation);

}
