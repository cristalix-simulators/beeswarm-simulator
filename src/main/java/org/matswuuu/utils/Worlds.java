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
    START("Начальная")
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
