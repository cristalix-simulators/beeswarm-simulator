package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.bee.service.BeeService;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeTypeQuestRequirementProvider implements QuestRequirementProvider {

    BeeService beeService;

    private int getTotalBeeTypes() {
        return beeService.getBeeTypes().size();
    }

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.DISCOVER_BEE_TYPE
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Collection<QuestRequirement> questRequirements) {
        var required = (long) Math.min(gamePlayer.getBees().getDiscoveredBees() + 1, getTotalBeeTypes());
        var requirements = Map.of(QuestRequirement.EMPTY_KEY, required);
        return Map.of(QuestRequirement.DISCOVER_BEE_TYPE, requirements);
    }

}
