package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.data.amulet.Amulet;
import dev.matswuuu.beeswarm.data.amulet.AmuletMap;
import dev.matswuuu.beeswarm.effect.EffectMap;
import dev.matswuuu.beeswarm.guide.GuideState;
import dev.matswuuu.beeswarm.hive.bee.BeeList;
import dev.matswuuu.beeswarm.invoice.subscription.Subscription;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestMap;
import dev.matswuuu.beeswarm.structure.blender.BlenderItem;
import dev.matswuuu.sprukkit.library.data.cooldown.Cooldownable;
import dev.matswuuu.sprukkit.library.game.player.GamePlayer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document
@FieldDefaults(level = AccessLevel.PRIVATE)
@Setter
@Getter
public class User extends GamePlayer implements Cooldownable {

    Map<Equipment, AbstractShopItem> equipment = new EnumMap<>(Equipment.class);
    Map<String, AbstractItem> items = new HashMap<>();
    BeeList bees = new BeeList();
    AmuletMap amulets = new AmuletMap();
    Map<String, Long> cooldownMap = new HashMap<>();
    Set<EnemyMob> mobs = new HashSet<>();
    QuestMap quests = new QuestMap();
    Map<String, BadgeData> badges = new HashMap<>();
    Map<String, Subscription> subscriptions = new HashMap<>();
    Map<String, Long> limitedItemsPurchased = new HashMap<>();
    Map<LeaderboardKey, Double> leaderboardData = new EnumMap<>(LeaderboardKey.class);
    EffectMap effects = new EffectMap();

    double pollen;
    double honey;
    // todo: move later to leaderboard data
    int battlePoints;
    BlenderItem blenderItem;
    GuideState guideState = new GuideState();

    @Transient
    StatMap statMap = new StatMap();
    @Transient
    List<EnemyMob> targetMobs = new ArrayList<>();
    @Transient
    boolean converting;

    public User(UUID id) {
        super(id);
    }

    @Override
    public String getUniqueId() {
        return id.toString();
    }

}
