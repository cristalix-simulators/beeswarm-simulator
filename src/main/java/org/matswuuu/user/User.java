package org.matswuuu.user;

import lombok.*;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.user.badge.Badge;
import org.matswuuu.utils.Pair;


import java.util.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {

    final Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    final Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    final Map<Integer, Bee> bees = new HashMap<>();
    final Map<String, Amulet> amulets = new HashMap<>();
    final Map<AbstractItem, Integer> items = new HashMap<>();
    final Map<String, EffectContainer> effects = new HashMap<>();
    final Map<UUID, Long> cooldowns = new HashMap<>();
    final Map<UUID, EnemyMob> mobs = new HashMap<>();
    final Map<String, Pair<Integer, Quest>> quests = new LinkedHashMap<>();
    final Map<String, Badge> badges = new LinkedHashMap<>();
    final Set<String> purchasedInvoices = new HashSet<>();
    final List<EnemyMob> targetMobs = new ArrayList<>();
    final UUID uuid;

    double pollen = 0;
    double honey = 0;
    double capacity = 0;
    int battlePoints = 0;

    BlenderItem blenderItem;

    boolean converting = false;

    public User(UUID uuid) {
        this.uuid = uuid;

        for (val value : Stats.values())
            stats.put(value, value.getDefaultValue());
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

    public void changeHoneyAmount(double amount) {
        honey += amount;
    }

    public void changePollenAmount(double amount) {
        pollen += amount;
    }

    public void changeStats(Stats stat, double percent) {
        stats.merge(stat, percent, Double::sum);
    }

    public void damage(double damage) {
        val player = getPlayer();
        player.damage(damage - damage * stats.get(Stats.DEFENSE));

        val vector = player.getLocation().toVector().multiply(-0.01);
        vector.setY(vector.getY() * -0.01);
        player.setVelocity(vector);
    }

    public void setCooldown(UUID key) {
        cooldowns.put(key, System.currentTimeMillis());
    }

}
