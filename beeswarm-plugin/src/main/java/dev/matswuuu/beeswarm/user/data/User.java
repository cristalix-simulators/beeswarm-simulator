package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.StatName;
import dev.matswuuu.beeswarm.amulet.data.AmuletMap;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.bee.data.BeeList;
import dev.matswuuu.beeswarm.celebration.data.CelebrationData;
import dev.matswuuu.beeswarm.data.item.equipable.Equipment;
import dev.matswuuu.beeswarm.effect.EffectMap;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.quest.data.QuestMap;
import dev.matswuuu.beeswarm.stat.data.StatMap;
import dev.matswuuu.beeswarm.structure.blender.BlenderItem;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.guide.GuideState;
import dev.matswuuu.guide.player.GuidePlayer;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;

@Document("${MONGO_COLLECTION}")
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User extends GamePlayer implements Cooldownable, GuidePlayer {

    Map<Equipment, EquipableItem> equipment = new EnumMap<>(Equipment.class);
    Map<String, AbstractItem> items = new HashMap<>();
    BeeList bees = new BeeList();
    AmuletMap amulets = new AmuletMap();
    Map<String, Long> cooldownMap = new HashMap<>();
    Set<EnemyMob> mobs = new HashSet<>();
    QuestMap quests = new QuestMap();
    Map<String, BadgeData> badges = new HashMap<>();
    Map<String, Perk> subscriptions = new HashMap<>();
    Map<String, Long> limitedItemsPurchased = new HashMap<>();
    Set<String> purchasedDonateItems = new HashSet<>();
    Map<LeaderboardKey, Double> leaderboardData = new EnumMap<>(LeaderboardKey.class);
    EffectMap effects = new EffectMap();
    Map<String, CelebrationData> celebrationDataMap = new HashMap<>();
    BattlePassData battlePassData = new BattlePassData();

    long vipUntil;
    double pollen;
    double honey;
    BlenderItem blenderItem;
    GuideState guideState = new GuideState();

    StatMap statMap = new StatMap();

    @Transient
    Map<String, Integer> bindMap = new HashMap<>();
    @Transient
    List<EnemyMob> targetMobs = new ArrayList<>();

    @Transient
    Map<String, Integer> fakeBalance = new HashMap<>();


    @Transient
    Field currentField;

    public User(UUID id) {
        super(id);
        battlePassData.getTiers().add(BattlePassConfiguration.FREE_TIER);
    }

    @Override
    public String getUniqueId() {
        return id.toString();
    }

    public boolean isVip() {
        return vipUntil >= System.currentTimeMillis();
    }

    public float getWalkSpeed() {
        var multiplier = subscriptions.containsKey("speed-walk") ? 1.15 : 1;
        var speed = statMap.getValue(StatName.MOVE_SPEED) * multiplier;
        return (float) Math.min(1, speed);
    }

    public float getCapacity() {
        var fieldMultiplier = 0F;
        if (currentField != null) {
            for (var e : currentField.getColors().entrySet()) {
                var statName = e.getKey().name() + "_FIELD_CAPACITY";
                fieldMultiplier += (float) (statMap.getValue(statName) * e.getValue() / 10F);
            }
        }

        return statMap.getValue(StatName.CAPACITY) *
                (statMap.getValue(StatName.CAPACITY_MULTIPLIER) + fieldMultiplier);
    }

    @Override
    public GuideState getGuideState() {
        return guideState;
    }

    @Override
    public void setGuideState(GuideState guideState) {
        this.guideState = guideState;
    }
}
