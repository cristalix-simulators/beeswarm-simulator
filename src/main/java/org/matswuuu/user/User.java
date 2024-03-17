package org.matswuuu.user;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;


import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    final UUID uuid;
    final Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    final Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    final Map<String, Amulet> amulets = new HashMap<>();
    final Map<AbstractItem, Integer> items = new HashMap<>();
    final Map<UUID, Bee> bees = new HashMap<>();
    final Map<String, EffectContainer> effects = new HashMap<>();
    final Map<UUID, Long> cooldowns = new HashMap<>();

    double pollen = 0L;
    double honey = 0L;
    double capacity = 0L;

    boolean converting = false;
    boolean onPollen = false;

    public User(UUID uuid) {
        this.uuid = uuid;

        for (val value : Stats.values())
            stats.put(value, value.getValue());
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public enum Equipment {
        HAT,
        BAG,
        BELT,
        BOOTS,
        TOOL,
        SPRINKLER
    }
}
