package dev.matswuuu.beeswarm.user;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.leaderboard.data.LeaderboardKey;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PollenManager {

    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    FieldService fieldService;

    public double multiplyCritical(User user, double base) {
        var random = new Random();
        var stats = user.getStats();

        if (random.nextInt(100) <= stats.get(Stats.CRITICAL_CHANCE))
            base *= stats.get(Stats.CRITICAL_POWER);
        if (random.nextInt(100) <= stats.get(Stats.SUPER_CRITICAL_CHANCE))
            base += base * stats.get(Stats.SUPER_CRITICAL_POWER);

        return base;
    }

    public void collectPollen(User user, FlowerBlock flowerBlock, double collected) {
        var field = fieldService.getField(flowerBlock);
        if (field == null) return;

        var hasSubscription = user.getSubscriptions().containsKey("double_pollen");
        if (hasSubscription) collected *= 2;

        collected = multiplyCritical(user, collected);
        var fieldBlockColor = flowerBlock.getColor();
        var stats = user.getStats();

        Stats colorPollen;
        Stats instantColorPollen;
        QuestRequirement fieldRequirementColorPollen;
        QuestRequirement requirementColorPollen;
        LeaderboardKey leaderboardPollenColorKey;
        switch (fieldBlockColor) {
            case RED -> {
                colorPollen = Stats.RED_POLLEN;
                instantColorPollen = Stats.INSTANT_RED_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_RED_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_RED_POLLEN;
                leaderboardPollenColorKey = LeaderboardKey.RED_POLLEN;
            }
            case BLUE -> {
                colorPollen = Stats.BLUE_POLLEN;
                instantColorPollen = Stats.INSTANT_BLUE_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_BLUE_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_BLUE_POLLEN;
                leaderboardPollenColorKey = LeaderboardKey.BLUE_POLLEN;
            }
            case WHITE -> {
                colorPollen = Stats.WHITE_POLLEN;
                instantColorPollen = Stats.INSTANT_WHITE_CONVERSION;
                fieldRequirementColorPollen = QuestRequirement.COLLECT_WHITE_POLLEN_FROM_FIELD;
                requirementColorPollen = QuestRequirement.COLLECT_WHITE_POLLEN;
                leaderboardPollenColorKey = LeaderboardKey.WHITE_POLLEN;
            }
            default -> throw new RuntimeException();
        }

        var amount = user.getBees().stream()
                .filter(Objects::nonNull)
                .count();
        if (amount < field.getBeesRequired()) {
            log.warn("{}({}) collected pollen from unreachable field",
                    user.getPlayer().getName(), user.getId());
            beeSwarmWorldService.teleportToSpawn(user, "start");
            return;
        }

        var fieldBoost = 1 + user.getEffects().entrySet(FieldEffectContainer.class).stream()
                .filter(c -> ((FieldEffectContainer) c.getValue()).getField().equals(field.getName()))
                .mapToDouble(c -> ((FieldEffectContainer) c.getValue()).getFieldBuffs().get(Stats.POLLEN))
                .sum();

        var pollen = (collected + flowerBlock.getValue()) * stats.get(Stats.POLLEN) * stats.get(colorPollen) * fieldBoost;
        var userPollen = user.getPollen();
        var userCapacity = stats.get(Stats.CAPACITY) * stats.get(Stats.CAPACITY_MULTIPLIER);

        if (flowerBlock.getFieldColor() != Field.FieldColor.INFINITIVE && userPollen + pollen > userCapacity) {
            user.setPollen(userCapacity);
            MessageUtil.sendMessage(user, "beeswarm.field.backpackisfull");
            return;
        }

        var fieldName = field.getName();
        new UserCompleteTaskEvent(user, fieldRequirementColorPollen, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN, pollen).callEvent();
        new UserCompleteTaskEvent(user, requirementColorPollen, pollen).callEvent();

        var event = new UserCollectPollenEvent(user, flowerBlock, field, pollen);
        event.callEvent();
        if (event.isCancelled()) return;

        var userLeaderboardData = user.getLeaderboardData();
        userLeaderboardData.merge(leaderboardPollenColorKey, (long) pollen, Long::sum);

        var honey = 0D;
        if (flowerBlock.getGooRemoveTime() != 0) {
            honey += pollen * (0.4 + stats.get(Stats.GOO));
            new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_GOO_FROM_FIELD, field.getName(), pollen).callEvent();
            new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_GOO, pollen).callEvent();
        }

        var instantHoney = pollen * stats.get(Stats.INSTANT_CONVERSION);
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = pollen * stats.get(instantColorPollen);
        honey += instantHoney;
        pollen -= instantHoney;

        instantHoney = pollen * stats.get(Stats.GOO_CONVERSION);
        honey += instantHoney;
        pollen -= instantHoney;

        honey *= stats.get(Stats.HONEY_PER_POLLEN);

        if (honey > 0) new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();

        log.debug("{} collected pollen {}, honey {}", user.getId(), pollen, honey);
        new PlayerStartNextGuideStageEvent(user.getPlayer(), 2).callEvent();

        giveRandomItem(user, field);

        userRepository.changeHoneyAmount(user, honey);
        userRepository.changePollenAmount(user, pollen);
        userLeaderboardData.merge(LeaderboardKey.TOTAL_HONEY, (long) honey, Long::sum);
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
