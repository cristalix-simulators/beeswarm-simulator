package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.badge.BadgeService;
import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.mob.UserDefeatEnemyMobEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.quest.BearQuestService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.event.EventHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.Random;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserService {

    BeeSwarmWorldService beeSwarmWorldService;
    UserRepository userRepository;
    FieldService fieldService;

    @EventHandler
    public void onUserDefeatEnemyMob(UserDefeatEnemyMobEvent event) {
        var user = event.getGamePlayer();
        var mob = event.getMob();
        var mobName = mob.getName();
        var battlePoints = mob.getBattlePoints();
        user.setBattlePoints(user.getBattlePoints() + battlePoints);

        if (mobName.contains("%"))
            mobName = mobName.substring(0, mobName.length() - 2);

        new UserCompleteTaskEvent(user, QuestRequirement.ADD_BATTLEPOINT, battlePoints).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.KILL_MOB, mobName, 1L).callEvent();
    }

    public double multiplyCritical(User user, double base) {
        var random = new Random();
        var stats = user.getStats();

        if (random.nextInt(100) <= stats.get(Stats.CRITICAL_CHANCE))
            base *= stats.get(Stats.CRITICAL_POWER);
        if (random.nextInt(100) <= stats.get(Stats.SUPER_CRITICAL_CHANCE))
            base += base * stats.get(Stats.SUPER_CRITICAL_POWER);

        return base;
    }

    public void collectPollen(User user, FlowerBlock fb, double collected) {
        var field = fieldService.getField(fb);
        if (field == null) return;

        var hasSubscription = user.getSubscriptions().containsKey("double_pollen");
        if (hasSubscription) collected *= 2;

        collected = multiplyCritical(user, collected);
        var fbColor = fb.getColor();
        var stats = user.getStats();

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

        var amount = user.getBees().stream()
                .filter(Objects::nonNull)
                .count();
        if (amount < field.getBeesRequired()) {
            log.warn("{}({}) collected pollen from unreachable field",
                    user.getPlayer().getName(), user.getId());
            beeSwarmWorldService.teleportToSpawn(user, "start");
            return;
        }

        var fieldBoostPercent = field.getActiveBoosts().get(user.getId());
        var percent = fieldBoostPercent == null ? 1 :
                fieldBoostPercent.values().stream().mapToDouble(Double::doubleValue).sum() + 1;

        var pollen = (long) ((collected + fb.getValue()) * stats.get(Stats.POLLEN) * stats.get(colorPollen) * percent);
        var userPollen = user.getPollen();
        var userCapacity = user.getCapacity();
        if (userPollen + pollen > userCapacity) {
            user.setPollen(userCapacity);
            MessageUtil.sendMessage(user, "beeswarm.field.backpackisfull");
            return;
        }

        new UserCollectPollenEvent(user, fb, pollen).callEvent();

        var fieldName = field.getName();
        new UserCompleteTaskEvent(user, fieldRequirementColorPollen, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN, pollen).callEvent();
        new UserCompleteTaskEvent(user, requirementColorPollen, pollen).callEvent();

        if (fb.getFieldColor() == Field.FieldColor.INFINITY) {
            userRepository.changeHoneyAmount(user, pollen);
            return;
        }

        long honey = 0;
        if (fb.getGoo() != 0) {
            honey += (long) (pollen * (0.4 + stats.get(Stats.GOO)));

            new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_GOO_FROM_FIELD, field.getName(), pollen).callEvent();
            new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_GOO, pollen).callEvent();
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

        new UserCompleteTaskEvent(user, QuestRequirement.MAKE_HONEY, honey).callEvent();

        log.info("{}({}) collected pollen {}, honey {}",
                user.getPlayer().getName(), user.getId(), pollen, honey);
        new PlayerStartNextGuideStageEvent(user.getPlayer(), 2).callEvent();

        userRepository.changeHoneyAmount(user, honey);
        userRepository.changePollenAmount(user, pollen);
    }

}
