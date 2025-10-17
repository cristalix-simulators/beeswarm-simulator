package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.bee.BeeService;
import dev.matswuuu.beeswarm.data.entity.bee.BeeRarity;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeTypeQuestRequirementProvider implements QuestRequirementProvider {

    private static final Set<BeeRarity> BEE_RARITIES = EnumSet.of(
            BeeRarity.COMMON,
            BeeRarity.RARE,
            BeeRarity.EPIC,
            BeeRarity.LEGENDARY
    );

    BeeService beeService;

    private int getTotalBeeTypes() {
        return beeService.getBeeTypes().stream()
                .filter(beeType -> BEE_RARITIES.contains(beeType.getRarity()))
                .toList()
                .size();
    }

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.DISCOVER_BEE_TYPE
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Double>> getRequirements(
            User gamePlayer, int hardness, Set<QuestRequirement> questRequirements) {
        var discovered = gamePlayer.getBees().getDiscoveredBees();
        var total = getTotalBeeTypes();

        if (discovered >= total) {
            return new HashMap<>();
        } else {
            var requirements = Map.of(QuestRequirement.EMPTY_KEY, discovered + 1D);
            return Map.of(QuestRequirement.DISCOVER_BEE_TYPE, requirements);
        }
    }

}
