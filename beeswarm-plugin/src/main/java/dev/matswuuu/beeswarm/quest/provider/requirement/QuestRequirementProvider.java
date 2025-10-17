package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;

import java.util.Map;
import java.util.Set;

public interface QuestRequirementProvider {

    Set<QuestRequirement> getHandleRequirements();

    Map<QuestRequirement, Map<String, Double>> getRequirements(
            User gamePlayer, int hardness, Set<QuestRequirement> questRequirements);

}
