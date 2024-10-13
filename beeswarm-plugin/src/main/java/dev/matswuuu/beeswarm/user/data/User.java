package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.effect.EffectMap;
import dev.matswuuu.beeswarm.hive.bee.BeeList;
import dev.matswuuu.beeswarm.invoice.subscription.Subscription;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.amulet.Amulet;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestMap;
import dev.matswuuu.beeswarm.structure.blender.BlenderItem;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document
@FieldDefaults(level = AccessLevel.PRIVATE)
@Data
public class User implements GamePlayer {

    @Id
    final UUID id;

    Map<Equipment, AbstractShopItem> equipment = new EnumMap<>(Equipment.class);
    Map<String, AbstractItem> items = new HashMap<>();
    BeeList bees = new BeeList();
    Map<String, Amulet> amulets = new HashMap<>();
    Map<String, Long> cooldownMap = new HashMap<>();
    Set<EnemyMob> mobs = new HashSet<>();
    QuestMap quests = new QuestMap();
    Map<String, BadgeData> badges = new HashMap<>();
    Map<String, Subscription> subscriptions = new HashMap<>();
    Map<String, Long> limitedItemsPurchased = new HashMap<>();
    Map<LeaderboardKey, Long> leaderboardData = new EnumMap<>(LeaderboardKey.class);
    EffectMap effects = new EffectMap();

    @Transient
    Map<Stats, Float> stats = new EnumMap<>(Stats.class);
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
    boolean converting;

    public User(UUID id) {
        this.id = id;

        for (var value : Stats.VALUES)
            stats.put(value, value.getDefaultValue());
    }

}
