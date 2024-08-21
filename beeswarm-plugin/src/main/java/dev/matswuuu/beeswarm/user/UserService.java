package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.event.user.pollen.UserCollectPollenEvent;
import dev.matswuuu.beeswarm.event.user.guide.PlayerStartNextGuideStageEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

        var fieldBoost = 1 + user.getEffects().entrySet(FieldEffectContainer.class).stream()
                .filter(c -> ((FieldEffectContainer) c.getValue()).getField().equals(field.getName()))
                .mapToDouble(c -> ((FieldEffectContainer) c.getValue()).getFieldBuffs().get(Stats.POLLEN))
                .sum();

        var pollen = (collected + fb.getValue()) * stats.get(Stats.POLLEN) * stats.get(colorPollen) * fieldBoost;
        var userPollen = user.getPollen();
        var userCapacity = user.getCapacity();
        if (fb.getFieldColor() != Field.FieldColor.INFINITIVE && userPollen + pollen > userCapacity) {
            user.setPollen(userCapacity);
            MessageUtil.sendMessage(user, "beeswarm.field.backpackisfull");
            return;
        }

        var event = new UserCollectPollenEvent(user, fb, field, pollen);
        event.callEvent();
        if (event.isCancelled()) return;

        var fieldName = field.getName();
        new UserCompleteTaskEvent(user, fieldRequirementColorPollen, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN_FROM_FIELD, fieldName, pollen).callEvent();
        new UserCompleteTaskEvent(user, QuestRequirement.COLLECT_ANY_POLLEN, pollen).callEvent();
        new UserCompleteTaskEvent(user, requirementColorPollen, pollen).callEvent();

        if (fb.getFieldColor() == Field.FieldColor.INFINITIVE) {
            userRepository.changeHoneyAmount(user, pollen);
            return;
        }

        double honey = 0;
        if (fb.getGooRemoveTime() != 0) {
            honey += (long) (pollen * (0.4 + stats.get(Stats.GOO)));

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

        userRepository.changeHoneyAmount(user, honey);
        userRepository.changePollenAmount(user, pollen);
        user.setTotalHoney(user.getTotalHoney() + honey);
    }

}
