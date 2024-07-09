package org.matswuuu.user.data;

import dev.matswuuu.game.player.GamePlayer;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.badge.data.BadgeData;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.amulet.Amulet;
import org.matswuuu.invoice.subscription.Subscription;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.quest.data.QuestMap;
import org.matswuuu.structures.blender.BlenderItem;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.convert.ValueConverter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document("BSS_players")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public final class User implements GamePlayer {

    @Id
    UUID id;
    Map<Equipment, AbstractShopItem> equipment = new EnumMap<>(Equipment.class);
    List<Bee> bees = new ArrayList<>();
    Map<String, Amulet> amulets = new HashMap<>();
    Map<AbstractItem, Integer> items = new HashMap<>();
    Map<String, Long> cooldowns = new HashMap<>();
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    QuestMap quests = new QuestMap();
    Map<String, BadgeData> badges = new HashMap<>();
    Map<String, Subscription> subscriptions = new HashMap<>();
    Map<String, Integer> limitedItemsPurchased = new HashMap<>();

    @Transient
    Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    @Transient
    List<EnemyMob> targetMobs = new ArrayList<>();

    @NonFinal
    long timeout;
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

    @Transient
    @NonFinal
    double capacity;
    @Transient
    @NonFinal
    boolean converting;

    public User(UUID id) {
        this.id = id;

        for (var value : Stats.VALUES)
            stats.put(value, value.getDefaultValue());
    }

}
