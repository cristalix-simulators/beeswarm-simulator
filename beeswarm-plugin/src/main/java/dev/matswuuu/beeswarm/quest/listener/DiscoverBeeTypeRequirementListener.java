package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class DiscoverBeeTypeRequirementListener {

    @GenericEventHandler
    public void onUserStartQuest(UserStartQuestEvent event) {
        var quest = event.getQuest();
        if (!quest.getRequirements().containsKey(QuestRequirement.RAISE_BEE_LEVEL)) return;

        var user = event.getGamePlayer();
        var uniqueTypesAmount = user.getBees().stream()
                .filter(Objects::nonNull)
                .map(bee -> bee.getBeeType().getName())
                .collect(Collectors.toSet())
                .size();

        new UserCompleteTaskEvent(user, QuestRequirement.DISCOVER_BEE_TYPE, uniqueTypesAmount).callEvent();
    }

}
