package dev.matswuuu.beeswarm.data.world.construction;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public abstract class WorldConstruction {

    UUID worldId;
    List<Vector> blocks;

    public WorldConstruction(World world, List<Vector> blocks) {
        this(world.getUID(), blocks);
    }

    public WorldConstruction(World world) {
        this(world, new ArrayList<>());
    }

    public WorldConstruction(UUID worldId) {
        this(worldId, new ArrayList<>());
    }

    public World getWorld() {
        return Bukkit.getWorld(worldId);
    }

    public Collection<Vector> getVectors() {
        return blocks;
    }

    public List<Block> getBlocks() {
        var world = getWorld();
        return blocks.stream()
                .map(v -> world.getBlockAt(v.getBlockX(), v.getBlockY(), v.getBlockZ()))
                .toList();
    }

    public List<Location> getLocations() {
        var world = getWorld();
        return blocks.stream()
                .map(v -> new Location(world, v.getX(), v.getY(), v.getZ()))
                .toList();
    }

}
