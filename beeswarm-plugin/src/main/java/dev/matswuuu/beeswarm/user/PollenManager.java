package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.field.flower.InfinitiveFlowerBlock;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.server.v1_12_R1.MinecraftServer;
import org.apache.commons.lang3.RandomUtils;
import org.spigotmc.AsyncCatcher;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PollenManager {

    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    FieldService fieldService;

    public double multiplyCritical(User user, double base) {
        var stats = user.getStatMap();

        if (RandomUtils.nextDouble(0, 1) <= stats.getValue(StatName.CRITICAL_CHANCE))
            base *= stats.getValue(StatName.CRITICAL_POWER);
        if (RandomUtils.nextDouble(0, 1) <= stats.getValue(StatName.SUPER_CRITICAL_CHANCE))
            base += base * stats.getValue(StatName.SUPER_CRITICAL_POWER);

        return base;
    }

    public double[] collectPollen(User user, FlowerBlock flowerBlock, double collected) {
        var field = fieldService.getField(flowerBlock);
        if (field == null) return new double[]{0, 0};

        collected = multiplyCritical(user, collected);
        var fieldBlockColor = flowerBlock.getColor();
        var statMap = user.getStatMap();

        String colorPollen;
        String instantColorPollen;
        QuestRequirement fieldRequirementColorPollen;
        QuestRequirement requirementColorPollen;
        LeaderboardKey leaderboardPollenColorKey;
        switch (fieldBlockColor) {
            case RED -> {
                colorPollen = StatName.RED_POLLEN;
                instantColorPollen = StatName.INSTANT_RED_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_RED_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_RED_POLLEN;
                leaderboardPollenColorKey = LeaderboardKey.RED_POLLEN;
            }
            case BLUE -> {
                colorPollen = StatName.BLUE_POLLEN;
                instantColorPollen = StatName.INSTANT_BLUE_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_BLUE_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_BLUE_POLLEN;
                leaderboardPollenColorKey = LeaderboardKey.BLUE_POLLEN;
            }
            case WHITE -> {
                colorPollen = StatName.WHITE_POLLEN;
                instantColorPollen = StatName.INSTANT_WHITE_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_WHITE_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_WHITE_POLLEN;
                leaderboardPollenColorKey = LeaderboardKey.WHITE_POLLEN;
            }
            default -> throw new RuntimeException();
        }

        var player = user.getPlayer();
        var amount = user.getBees().stream()
                .filter(Objects::nonNull)
                .count();
        if (amount < field.getBeesRequired()) {
            log.warn("{}({}) collected pollen from unreachable field",
                    player.getName(), user.getId());
            beeSwarmWorldService.teleportToSpawn(user, WorldName.START);
            return new double[]{0, 0};
        }

        var fieldBoost = 1 + user.getEffects().entrySet(FieldEffectContainer.class).stream()
                .filter(c -> ((FieldEffectContainer) c.getValue()).getField().equals(field.getName()))
                .mapToDouble(c -> ((FieldEffectContainer) c.getValue()).getFieldBuffs().get(StatName.POLLEN))
                .sum();

        var pollen = (collected + flowerBlock.getValue()) *
                statMap.getValue(StatName.POLLEN) *
                statMap.getValue(colorPollen) *
                fieldBoost;
        var userPollen = user.getPollen();
        var userCapacity = statMap.getValue(StatName.CAPACITY) * statMap.getValue(StatName.CAPACITY_MULTIPLIER);

        if (!(flowerBlock instanceof InfinitiveFlowerBlock) && userPollen + pollen > userCapacity) {
            user.setPollen(Math.max(userPollen, userCapacity));
            MessageUtil.sendMessage(user, "beeswarm.field.backpackisfull");
            return new double[]{0, 0};
        }

        var fieldName = field.getName();
        new UserCompleteTaskEvent(user, fieldRequirementColorPollen, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN, pollen).callEvent();
        new UserCompleteTaskEvent(user, requirementColorPollen, pollen).callEvent();

        var event = new UserCollectPollenEvent(user, flowerBlock, field, pollen);
        event.callEvent();
        if (event.isCancelled()) return new double[]{0, 0};

        var userLeaderboardData = user.getLeaderboardData();
        userLeaderboardData.merge(leaderboardPollenColorKey, pollen, Double::sum);

        var honey = 0D;
        if (flowerBlock.getGooRemoveTime() != 0) {
            honey += pollen * statMap.getValue(StatName.GOO);
            new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_GOO_FROM_FIELD, field.getName(), pollen).callEvent();
            new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_GOO, pollen).callEvent();
        }

        var instantHoney = pollen * statMap.getValue(StatName.INSTANT_CONVERSION);
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = pollen * statMap.getValue(instantColorPollen);
        honey += instantHoney;
        pollen -= instantHoney;

        if (flowerBlock.getGooRemoveTime() != 0) {
            instantHoney = pollen * statMap.getValue(StatName.GOO_CONVERSION);
            honey += instantHoney;
            pollen -= instantHoney;
        }

        honey *= statMap.getValue(StatName.HONEY_PER_POLLEN);

        if (pollen > 0 && !(flowerBlock instanceof InfinitiveFlowerBlock)) {
            userRepository.changePollenAmount(user, pollen);
        }

        if (honey > 0) {
            userRepository.changeHoneyAmount(user, honey);
            new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();
            userLeaderboardData.merge(LeaderboardKey.TOTAL_HONEY, honey, Double::sum);
        }

        giveRandomItem(user, field);

        return new double[]{pollen, honey};
    }

    private void giveRandomItem(User user, Field field) {
        var id = "field-random-item";
        var current = System.currentTimeMillis();
        var userCooldownMap = user.getCooldownMap();
        if (userCooldownMap.getOrDefault(id, 0L) > current) return;

        userCooldownMap.put(id, current + TimeUnit.MINUTES.toMillis(2));

        var itemName = field.getItemDrop().get();
        if (itemName != null) {
            new RewardUserEvent(user, I18N.BEESWARM_FIELD_FOUND_ITEM)
                    .setItems(Map.of(itemName, 1L))
                    .callEvent();
        }
    }

}
