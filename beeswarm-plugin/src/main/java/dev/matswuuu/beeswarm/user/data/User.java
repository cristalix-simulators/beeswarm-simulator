package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.invoice.subscription.Subscription;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.amulet.Amulet;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.quest.data.QuestMap;
import dev.matswuuu.beeswarm.structures.blender.BlenderItem;
import dev.matswuuu.beeswarm.user.mongo.converter.item.AbstractItemToStringConverter;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.convert.ValueConverter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document("BSS_players")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class User implements GamePlayer {

    @Id
    UUID id;
    Map<Equipment, AbstractShopItem> equipment = new EnumMap<>(Equipment.class);
    List<Bee> bees = new ArrayList<>();
    Map<String, Amulet> amulets = new HashMap<>();
    Map<AbstractItem, Integer> items = new HashMap<>();
    Map<String, Long> cooldownMap = new HashMap<>();
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    QuestMap quests = new QuestMap();
    Map<String, BadgeData> badges = new HashMap<>();
    Map<String, Subscription> subscriptions = new HashMap<>();
    Map<String, Integer> limitedItemsPurchased = new HashMap<>();
    Map<String, EffectContainer> activeEffects = new HashMap<>();

    @Transient
    Map<Stats, Double> stats = new EnumMap<>(Stats.class);
    @Transient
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
