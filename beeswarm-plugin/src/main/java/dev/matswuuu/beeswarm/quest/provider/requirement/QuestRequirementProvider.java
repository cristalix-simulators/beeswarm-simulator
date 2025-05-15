package dev.matswuuu.beeswarm.quest.provider.requirement;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public interface QuestRequirementProvider {

    Set<QuestRequirement> getHandleRequirements();

    Map<QuestRequirement, Map<String, Long>> getRequirements(
            User gamePlayer, int hardness, Collection<QuestRequirement> questRequirements);

}
