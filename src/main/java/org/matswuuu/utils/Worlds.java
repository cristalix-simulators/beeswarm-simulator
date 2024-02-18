package org.matswuuu.utils;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

import java.util.Arrays;

@Getter
public enum Worlds {
    START("Начальная", 0, 102, 0),
    GATE_5("Локация за 5 пчел", 0, 102, 0),
    GATE_10("Локация за 10 пчел", 0, 102, 0),
    GATE_15("Локация за 15 пчел", 0, 102, 0),
    GATE_20("Локация за 20 пчел", 0, 102, 0),
    GATE_25("Локация за 25 пчел", 0, 102, 0),
    GATE_30("Локация за 30 пчел", 0, 102, 0),
    ;

    private final String name;
    private final int x;
    private final int y;
    private final int z;
    private final World world;

    Worlds(String name, int x, int y, int z) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;

        world = Bukkit.getServer().createWorld(
                new WorldCreator(name().toLowerCase())
        );
    }

    public static Worlds getWorld(World world) {
        return Arrays.stream(values())
                .filter(w -> w.getWorld().equals(world))
                .findFirst()
                .orElse(null);
    }

    public void spawn(Player player) {
        player.teleport(new Location(world, x, y, z));
    }
}
