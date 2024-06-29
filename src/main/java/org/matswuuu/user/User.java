package org.matswuuu.user;

import dev.matswuuu.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.invoice.subscription.Subscription;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.quest.QuestMap;
import org.matswuuu.structures.blender.BlenderItem;
import org.matswuuu.user.badge.Badge;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public final class User implements GamePlayer {

    Map<Equipment, AbstractItem> equipment = new EnumMap<>(Equipment.class);
    Map<Integer, Bee> bees = new HashMap<>();
    Map<String, Amulet> amulets = new HashMap<>();
    Map<AbstractItem, Integer> items = new HashMap<>();
    Map<String, Long> cooldowns = new HashMap<>();
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    QuestMap quests = new QuestMap();
    Map<String, Badge> badges = new HashMap<>();
    Map<String, Subscription> subscriptions = new HashMap<>();
    Map<String, Integer> limitedItemsPurchased = new HashMap<>();
    UUID id;

    Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    List<EnemyMob> targetMobs = new ArrayList<>();

    @NonFinal
    double pollen;
    @NonFinal
    double honey;
    @NonFinal
    int battlePoints;
    @NonFinal
    long secondsPlayed;
    @NonFinal
    BlenderItem blenderItem;

    @NonFinal
    int guideIndex;

    @NonFinal
    double capacity;
    @NonFinal
    boolean converting;

    public User(UUID id) {
        this.id = id;

        for (val value : Stats.VALUES)
            stats.put(value, value.getDefaultValue());
    }

}
