package dev.matswuuu.beeswarm.quest.provider.progress;

import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;

import java.util.Set;

public interface QuestProgressProvider {

    Set<QuestRequirement> getHandleRequirements();

    double getProgress(User gamePlayer, QuestRequirement requirement, String key);

}
