package org.matswuuu.user;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.mob.UserDefeatEnemyMobEvent;
import org.matswuuu.event.user.UserCollectPollenEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.field.Field;
import org.matswuuu.field.FieldService;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.quest.QuestRequirement;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.world.BeeSwarmWorldService;
import org.matswuuu.utils.AdvancedModTransfer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public final class UserService implements InitializableManager {

    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    ItemService itemService;
    FieldService fieldService;
//    BadgeManager badgeManager;
//    QuestManager questManager;
//    GuideManager guideManager;

    public User getUser(Player player) {
        return player.getBungeePlayer();
    }

    public User getUser(UUID uuid) {
        return getUser(Bukkit.getPlayer(uuid));
    }

    @Override
    public void initialize() {
        AdvancedModTransfer.registerPlayerChannel("bss:loaded", (p, _) ->
                AdvancedModTransfer.changeModState(p));
    }

    @EventHandler
    public void onUserJoin(UserJoinEvent event) {
        val user = event.getUser();
        val player = user.getPlayer();

        val attribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        attribute.setBaseValue(100);
        player.setHealth(100);

        val items = user.getItems();
        val outData = new AdvancedModTransfer();

        for (val e : items.entrySet()) {
            val item = e.getKey();
            if (item instanceof InventoryItem)
                outData.writeString(item.getName())
                        .writeInt(itemService.getIndex(item))
                        .writeString(item.getLocalizedName())
                        .writeString(item.getDescription())
                        .writeString(item.getClass().getSimpleName())
                        .writeBoolean(item instanceof UsableItem)
                        .writeBoolean(item instanceof RepeatableUsableItem)
                        .writeInt(items.get(item));
        }

        outData.send("bss:add_items", user);
    }

    @EventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        val user = event.getUser();
        val mob = event.getMob();
        var mobName = mob.getName();
        val battlePoints = mob.getBattlePoints();
        user.setBattlePoints(user.getBattlePoints() + battlePoints);

        if (mobName.contains("%"))
            mobName = mobName.substring(0, mobName.length() - 2);

        complete(user, QuestRequirement.ADD_BATTLEPOINT, Map.of("", (long) battlePoints));
        complete(user, QuestRequirement.KILL_MOB, Map.of(mobName, 1L));
    }

    public void complete(User user, QuestRequirement requirement, Map<String, Long> map) {
//        badgeManager.complete(user, requirement, map);
//        questManager.complete(user, requirement, map);
    }

    public double multiplyCritical(User user, double base) {
        val random = new Random();
        val stats = user.getStats();

        if (random.nextInt(100) <= stats.get(Stats.CRITICAL_CHANCE))
            base *= stats.get(Stats.CRITICAL_POWER);
        if (random.nextInt(100) <= stats.get(Stats.SUPER_CRITICAL_CHANCE))
            base += base * stats.get(Stats.SUPER_CRITICAL_POWER);

        return base;
    }

    public void collectPollen(User user, FlowerBlock fb, double collected) {
        val field = fieldService.getField(fb);
        if (field == null) return;

        val hasSubscription = user.getSubscriptions().containsKey("double_pollen");
        if (hasSubscription) collected *= 2;

        collected = multiplyCritical(user, collected);
        val fbColor = fb.getColor();
        val stats = user.getStats();

        Stats colorPollen;
        Stats instantColorPollen;
        QuestRequirement fieldRequirementColorPollen;
        QuestRequirement requirementColorPollen;
        switch (fbColor) {
            case RED -> {
                colorPollen = Stats.RED_POLLEN;
                instantColorPollen = Stats.INSTANT_RED_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_RED_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_RED_POLLEN;
            }
            case BLUE -> {
                colorPollen = Stats.BLUE_POLLEN;
                instantColorPollen = Stats.INSTANT_BLUE_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_BLUE_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_BLUE_POLLEN;
            }
            case WHITE -> {
                colorPollen = Stats.WHITE_POLLEN;
                instantColorPollen = Stats.INSTANT_WHITE_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_WHITE_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_WHITE_POLLEN;
            }
            default -> throw new RuntimeException();
        }

        val amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();
        if (amount < field.getBeesRequired()) {
            log.warn("{}({}) collected pollen from unreachable field",
                    user.getPlayer().getName(), user.getId());
            beeSwarmWorldService.teleportToSpawn(user, "start");
            return;
        }

        val fieldBoostPercent = field.getBoostPercent().get(user.getId());
        val percent = fieldBoostPercent == null ? 1 :
                fieldBoostPercent.values().stream().mapToDouble(Double::doubleValue).sum() + 1;

        var pollen = (long) ((collected + fb.getValue()) * stats.get(Stats.POLLEN) * stats.get(colorPollen) * percent);
        val userPollen = user.getPollen();
        val userCapacity = user.getCapacity();
        if (userPollen + pollen > userCapacity) {
            user.setPollen(userCapacity);
            MessageUtil.sendMessage(user, "beeswarm.field.backpackisfull");
            return;
        }

        new UserCollectPollenEvent(user, fb, pollen).callEvent();

        val fieldName = field.getName();
        complete(user, fieldRequirementColorPollen, Map.of(fieldName, pollen));
        complete(user, QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, Map.of(fieldName, pollen));
        complete(user, QuestRequirement.COLLECT_ANY_POLLEN, Map.of("", pollen));
        complete(user, requirementColorPollen, Map.of("", pollen));

        if (fb.getFieldColor() == Field.FieldColor.INFINITY) {
            userRepository.changeHoneyAmount(user, pollen);
            return;
        }

        long honey = 0;
        if (fb.getGoo() != 0) {
            honey += (long) (pollen * (0.4 + stats.get(Stats.GOO)));

            complete(user, QuestRequirement.COLLECT_GOO_FROM_FIELD, Map.of(field.getName(), pollen));
            complete(user, QuestRequirement.COLLECT_GOO, Map.of("", pollen));
        }

        var instantHoney = (long) (pollen * stats.get(Stats.INSTANT_CONVERSION));
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = (long) (pollen * stats.get(instantColorPollen));
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = (long) (pollen * stats.get(Stats.GOO_CONVERSION));
        honey += instantHoney;
        pollen -= instantHoney;

        honey *= stats.get(Stats.HONEY_PER_POLLEN);

        complete(user, QuestRequirement.MAKE_HONEY, Map.of("", honey));

        log.info("{}({}) collected pollen {}, honey {}",
                user.getPlayer().getName(), user.getId(), pollen, honey);

//        guideManager.sendNextPath(user.getPlayer(), 2);

        userRepository.changeHoneyAmount(user, honey);
        userRepository.changePollenAmount(user, pollen);
    }

}
