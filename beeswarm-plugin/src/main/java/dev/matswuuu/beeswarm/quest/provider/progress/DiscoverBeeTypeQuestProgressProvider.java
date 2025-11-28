package dev.matswuuu.beeswarm.quest.provider.progress;

import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Set;

@Component
public class DiscoverBeeTypeQuestProgressProvider implements QuestProgressProvider {

    @Override
    public Set<QuestRequirement> getHandleRequirements() {
        return EnumSet.of(
                QuestRequirement.DISCOVER_BEE_TYPE
        );
    }

    @Override
    public double getProgress(User gamePlayer, QuestRequirement requirement, String key) {
        return gamePlayer.getBees().getDiscoveredBees();
    }

}
