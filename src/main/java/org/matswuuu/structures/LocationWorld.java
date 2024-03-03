package org.matswuuu.structures;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;

import java.util.Set;

@Getter
public class LocationWorld {
    private final String name;
    private final String localizedName;
    private final int x;
    private final int y;
    private final int z;
    private final World world;
    private final Set<Structure> structures;

    public LocationWorld(String name, String localizedName, int x, int y, int z, Set<Structure> structures) {
        this.name = name;
        this.localizedName = localizedName;
        this.x = x;
        this.y = y;
        this.z = z;
        this.structures = structures;

        world = Bukkit.getServer().createWorld(new WorldCreator(name));
    }
}
