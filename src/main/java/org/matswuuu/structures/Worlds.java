package org.matswuuu.structures;

import com.google.common.collect.ImmutableSet;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.matswuuu.field.Field;
import org.matswuuu.structures.blender.Blender;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.utils.Utils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Getter
public enum Worlds {
    START("Начальная", 0, 102, 0,
            ImmutableSet.of(
                    new InstantConverter(3, 101, 3, 0))),
    GATE_5("Локация за 5 пчел", 0, 102, 0,
            ImmutableSet.of(
                    new Booster(3, 101, 3, Field.FieldColor.RED),
                    new Booster(6, 101, 6, Field.FieldColor.BLUE))),
    GATE_10("Локация за 10 пчел", 0, 102, 0,
            ImmutableSet.of(
                    new InstantConverter(3, 101, 3, 1))),
    GATE_15("Локация за 15 пчел", 0, 102, 0,
            ImmutableSet.of(
                    new Blender())),
    GATE_20("Локация за 20 пчел", 0, 102, 0),
    GATE_25("Локация за 25 пчел", 0, 102, 0,
            ImmutableSet.of(
                    new Booster(3, 101, 3, Field.FieldColor.OTHER),
                    new InstantConverter(6, 101, 6, 2))),
    GATE_30("Локация за 30 пчел", 0, 102, 0),
    GATE_35("Локация за 35 пчел", 0, 102, 0),
    ;

    private final String name;
    private final int x;
    private final int y;
    private final int z;
    private final World world;
    private final Set<Structure> structures;

    Worlds(String name, int x, int y, int z, Set<Structure> structures) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.z = z;
        this.structures = structures;

        structures.forEach(s -> s.setWorld(name()));

        world = Bukkit.getServer().createWorld(
                new WorldCreator(name().toLowerCase()));
    }

    Worlds(String name, int x, int y, int z) {
        this(name, x, y, z, new HashSet<>());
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
