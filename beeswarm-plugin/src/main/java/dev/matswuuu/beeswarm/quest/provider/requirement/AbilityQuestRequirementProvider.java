package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AbilityQuestRequirementProvider implements QuestRequirementProvider {

    private static final int MAX_ABILITIES = 2;

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.DISCOVER_BEE_TYPE
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Collection<QuestRequirement> questRequirements) {
        var bees = gamePlayer.getBees();
        var abilities = bees.stream()
                .flatMap(bee -> bee.getAbilities().keySet().stream())
                .toList();
        if (abilities.size() <= 5) return Map.of();

//        var count = RandomUtils.nextInt(1, MAX_ABILITIES);
        var count = 2;
        var beesAmount = bees.getAmount();
        var requirements = new HashMap<String, Long>();
        var requiredAbilities = RandomUtil.getRandomElements(abilities, count);

        for (var ability : requiredAbilities) {
            var frequency = Collections.frequency(requiredAbilities, ability);
            requirements.put(ability, (long) frequency * beesAmount * hardness);
        }

        return Map.of(QuestRequirement.COLLECT_ABILITY, requirements);
    }

}
