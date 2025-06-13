package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeTypeQuestRequirementProvider implements QuestRequirementProvider {

    private static final Set<Bee.Rarity> BEE_RARITIES = EnumSet.of(
            Bee.Rarity.COMMON,
            Bee.Rarity.RARE,
            Bee.Rarity.EPIC,
            Bee.Rarity.LEGENDARY
    );

    BeeService beeService;

    private int getTotalBeeTypes() {
        return beeService.getBeeTypes().stream()
                .filter(beeType -> BEE_RARITIES.contains(beeType.rarity()))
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
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Set<QuestRequirement> questRequirements) {
        var discovered = gamePlayer.getBees().getDiscoveredBees();
        var total = getTotalBeeTypes();

        if (discovered >= total) {
            return new HashMap<>();
        } else {
            var requirements = Map.of(QuestRequirement.EMPTY_KEY, discovered + 1L);
            return Map.of(QuestRequirement.DISCOVER_BEE_TYPE, requirements);
        }
    }

}
