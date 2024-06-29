package org.matswuuu.quest.listener;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.quest.UserStartQuestEvent;
import org.matswuuu.quest.BearQuestService;
import org.matswuuu.quest.QuestRequirement;
import org.matswuuu.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DiscoverBeeTypeRequirementListener implements Listener {

    UserService userService;

    @EventHandler
    public void onUserStartQuest(UserStartQuestEvent event) {
        var quest = event.getQuest();
        if (!quest.getRequirements().containsKey(QuestRequirement.RAISE_BEE_LEVEL)) return;

        var user = event.getUser();
        var uniqueTypesAmount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .map(bee -> bee.getBeeType().getName())
                .collect(Collectors.toSet())
                .size();

        userService.complete(user, QuestRequirement.DISCOVER_BEE_TYPE, Map.of("", (long) uniqueTypesAmount));
    }

}
