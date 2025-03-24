package dev.matswuuu.beeswarm.bear.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.bear.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DiscoverBeeTypeRequirementListener {

    @GenericEventHandler
    public void onUserStartQuest(UserStartQuestEvent event) {
        var quest = event.getQuest();
        if (!quest.getRequirements().containsKey(QuestRequirement.DISCOVER_BEE_TYPE)) return;

        var gamePlayer = event.getGamePlayer();
        var amount = (double) gamePlayer.getBees().getDiscoveredBees();
        quest.complete(QuestRequirement.DISCOVER_BEE_TYPE, Map.of(QuestRequirement.EMPTY_KEY, amount));
    }

}
