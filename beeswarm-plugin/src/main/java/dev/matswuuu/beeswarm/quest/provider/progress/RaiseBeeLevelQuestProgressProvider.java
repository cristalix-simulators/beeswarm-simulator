package dev.matswuuu.beeswarm.quest.provider.progress;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
public class RaiseBeeLevelQuestProgressProvider implements QuestProgressProvider {

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return Set.of(QuestRequirement.RAISE_BEE_LEVEL);
    }

    @Override
    public double getProgress(User gamePlayer, QuestRequirement requirement, String key) {
        var requiredLevel = Integer.parseInt(key);
        return gamePlayer.getBees().stream()
                .filter(Objects::nonNull)
                .mapToInt(Bee::getLevel)
                .filter(level -> level >= requiredLevel)
                .count();
    }

}
