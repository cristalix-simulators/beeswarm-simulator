package org.matswuuu.user;

import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.hive.bee.token.Effect;
import org.matswuuu.item.AbstractItem;


import java.util.*;

@Getter @Setter
public class User {
    private final UUID uuid;
    private final Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    private final Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    private final Map<AbstractItem, Integer> items = new HashMap<>();
    private final Map<UUID, Bee> bees = new HashMap<>();
    private final Map<String, Effect> effects = new HashMap<>();
    private final Map<String, Long> cooldowns = new HashMap<>();

    private double pollen = 0L;
    private double honey = 0L;
    private double capacity = 0L;

    private boolean converting = false;
    private boolean onPollen = false;

    public User(UUID uuid) {
        this.uuid = uuid;

        for (val value : Stats.values()) {
            stats.put(value, value.getValue());
        }
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public enum Equipment {
        HELMET,
        CHESTPLATE,
        BELT,
        BOOTS,
        TOOL,
        SPRINKLER
    }
}
