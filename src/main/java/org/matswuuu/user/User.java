package org.matswuuu.user;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.user.badge.Badge;
import org.matswuuu.utils.Pair;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public final class User {

    Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    Map<Integer, Bee> bees = new HashMap<>();
    Map<String, Amulet> amulets = new HashMap<>();
    Map<AbstractItem, Integer> items = new HashMap<>();
    Map<String, EffectContainer> effects = new HashMap<>();
    Map<String, Long> cooldowns = new HashMap<>();
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    Map<String, Pair<Integer, Quest>> quests = new LinkedHashMap<>();
    Map<String, Badge> badges = new LinkedHashMap<>();
    Set<String> subscriptions = new HashSet<>();
    UUID uuid;

    List<EnemyMob> targetMobs = new ArrayList<>();

    @NonFinal
    double pollen;
    @NonFinal
    double honey;
    @NonFinal
    double capacity;
    @NonFinal
    int battlePoints;

    @NonFinal
    BlenderItem blenderItem;
    @NonFinal
    boolean converting;

    public User(UUID uuid) {
        this.uuid = uuid;

        for (val value : Stats.VALUES)
            stats.put(value, value.getDefaultValue());
    }

    public Player getPlayer() {
        return Bukkit.getPlayer(uuid);
    }

}
