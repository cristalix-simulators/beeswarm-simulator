package dev.matswuuu.beeswarm.user.data;

import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import dev.matswuuu.beeswarm.data.passive.PassiveAbilityData;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.amulet.data.AmuletMap;
import dev.matswuuu.beeswarm.badge.data.BadgeData;
import dev.matswuuu.beeswarm.battlepass.configuration.BattlePassConfiguration;
import dev.matswuuu.beeswarm.bee.data.BeeList;
import dev.matswuuu.beeswarm.celebration.data.CelebrationData;
import dev.matswuuu.beeswarm.data.passive.PassiveAbility;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.effect.EffectMap;
import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.quest.data.QuestMap;
import dev.matswuuu.beeswarm.stat.data.StatMap;
import dev.matswuuu.beeswarm.data.structure.blender.BlenderItem;
import dev.matswuuu.beeswarm.user.LeaderboardKey;
import dev.matswuuu.guide.GuideState;
import dev.matswuuu.guide.player.GuidePlayer;
import dev.matswuuu.sprukkit.data.cooldown.Cooldownable;
import dev.matswuuu.sprukkit.game.player.GamePlayer;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.Nullable;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Document("${MONGO_COLLECTION}")
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User extends GamePlayer implements Cooldownable, GuidePlayer {

    Map<EquipmentKey, String> equipment = new EnumMap<>(EquipmentKey.class);
    Map<String, AbstractItem> items = new LinkedHashMap<>();
    BeeList bees = new BeeList();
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

    // Cache
    @Transient
    Field currentField;
    @Transient
    FlowerBlock currentBlock;
    @Transient
    Map<PassiveAbility, PassiveAbilityData> passiveAbilities = new HashMap<>();

    public User(UUID id) {
        super(id);
        battlePassData.getTiers().add(BattlePassConfiguration.FREE_TIER);
    }

    @Override
    public String getUniqueId() {
        return id.toString();
    }

    @Override
    public GuideState getGuideState() {
        return guideState;
    }

    @Override
    public void setGuideState(GuideState guideState) {
        this.guideState = guideState;
    }

    public boolean isVip() {
        return vipUntil >= System.currentTimeMillis();
    }

    public float getWalkSpeed() {
        var multiplier = subscriptions.containsKey("speed-walk") ? 1.15 : 1;
        var speed = statMap.getValue(StatName.MOVE_SPEED) * multiplier;
        return (float) Math.max(-1, Math.min(1, speed));
    }

    public float getCapacity() {
        var fieldMultiplier = 1F;
        if (currentField != null) {
            for (var e : currentField.getColors().entrySet()) {
                var statName = e.getKey().name() + "_FIELD_CAPACITY";
                fieldMultiplier += (float) (statMap.getValue(statName) * e.getValue() / 10F);
            }
        }

        return statMap.getValue(StatName.CAPACITY) *
                statMap.getValue(StatName.CAPACITY_MULTIPLIER) * fieldMultiplier;
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> T getItem(String itemName) {
        var item = items.get(itemName);
        return item == null ? null : (T) item;
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractItem> Map<String, T> getItems(Predicate<AbstractItem> filter) {
        return items.values().stream()
                .filter(filter)
                .collect(Collectors.toMap(AbstractItem::getName, item -> (T) item));
    }

    public <T extends AbstractItem> Map<String, T> getItems(Class<T> type) {
        return getItems(type::isInstance);
    }

    @SuppressWarnings("unchecked")
    public <T extends EquipableItem> T getEquipment(EquipmentKey part) {
        var itemName = equipment.get(part);
        if (itemName == null) return null;
        var item = items.get(itemName);
        return item == null ? null : (T) item;
    }

    public EquipableItem setEquipment(EquipmentKey part, EquipableItem item) {
        var previous = equipment.put(part, item.getName());
        for (var passiveAbility : item.getPassiveAbilities()) {
            addPassiveAbility(passiveAbility);
        }
        if (previous == null) return null;

        var previousItem = (EquipableItem) items.get(previous);
        for (var passiveAbility : previousItem.getPassiveAbilities()) {
            removePassiveAbility(passiveAbility);
        }

        return previousItem;
    }

    public EquipableItem removeEquipment(EquipmentKey part) {
        var previous = equipment.remove(part);
        if (previous == null) return null;

        var previousItem = (EquipableItem) items.get(previous);
        for (var passiveAbility : previousItem.getPassiveAbilities()) {
            removePassiveAbility(passiveAbility);
        }

        return previousItem;
    }

    public List<Amulet> getAmulets() {
        return equipment.values().stream()
                .map(items::get)
                .filter(item -> item instanceof Amulet)
                .map(item -> (Amulet) item)
                .toList();
    }

    @SneakyThrows
    public void addPassiveAbility(PassiveAbility passiveAbility) {
        var dataClass = passiveAbility.getDataClass();
        var data = (PassiveAbilityData) dataClass.getDeclaredConstructor().newInstance();
        passiveAbilities.put(passiveAbility, data);
    }

    public void removePassiveAbility(PassiveAbility passiveAbility) {
        passiveAbilities.remove(passiveAbility);
    }

    public boolean hasPassiveAbility(PassiveAbility passiveAbility) {
        return passiveAbilities.containsKey(passiveAbility);
    }

    @SuppressWarnings("unchecked")
    public <T extends PassiveAbilityData> T getPassiveAbility(PassiveAbility passiveAbility) {
        return (T) passiveAbilities.get(passiveAbility);
    }

    public boolean hasPerk(String perkName) {
        return subscriptions.containsKey(perkName);
    }

    public boolean isLimitReached(String key, int limit) {
        return limit != -1 && limitedItemsPurchased.getOrDefault(key, 0L) >= limit;
    }

}
