package org.matswuuu.utils;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;

@Getter
public enum Worlds {
    WORLD("TEST"),
    START("Начальная"),
    GATE_5("Локация за 5 пчел"),
    GATE_10("Локация за 10 пчел"),
    GATE_15("Локация за 15 пчел"),
    GATE_20("Локация за 20 пчел"),
    GATE_25("Локация за 25 пчел"),
    GATE_30("Локация за 30 пчел")
    ;

    private final String name;
    private final World world;

    Worlds(String name) {
        this.name = name;

        world = Bukkit.getServer().createWorld(
                new WorldCreator(name().toLowerCase())
        );
    }

    public static Worlds getWorlds(World world) {
        return valueOf(world.getName().toUpperCase());
    }

    public void spawn(Player player) {
        player.teleport(
                new Location(world, 0, 100, 0)
        );
    }
}
