package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.bee.BeeRarity;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.RandomUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityQuestRequirementProvider implements QuestRequirementProvider {

    private static final int MAX_ABILITIES = 2;
    private static final Set<BeeRarity> BEE_RARITIES = EnumSet.of(
            BeeRarity.COMMON,
            BeeRarity.RARE,
            BeeRarity.EPIC,
            BeeRarity.LEGENDARY
    );

    BeeService beeService;

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.DISCOVER_BEE_TYPE
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Set<QuestRequirement> questRequirements) {
        var bees = gamePlayer.getBees();
        var abilities = beeService.getBeeTypes().stream()
                .filter(beeType -> BEE_RARITIES.contains(beeType.getRarity()))
                .flatMap(bee -> bee.getAbilities().keySet().stream())
                .toList();

        var count = RandomUtils.nextInt(1, MAX_ABILITIES);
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
