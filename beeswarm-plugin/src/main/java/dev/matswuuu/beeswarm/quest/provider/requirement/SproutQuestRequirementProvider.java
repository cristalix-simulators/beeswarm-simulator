package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Component
public class SproutQuestRequirementProvider implements QuestRequirementProvider {

    private static final double SCALE_FACTOR = 0.1;

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.DESTROY_SPROUT
        );
    }

    @Override
    public Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Collection<QuestRequirement> questRequirements) {
        var beesAmount = gamePlayer.getBees().getAmount();
        var pollenAmount = (long) Math.ceil(SCALE_FACTOR * beesAmount + 1) * hardness;
        var requirements = Map.of(QuestRequirement.EMPTY_KEY, pollenAmount);
        return Map.of(QuestRequirement.DESTROY_SPROUT, requirements);
    }

}
