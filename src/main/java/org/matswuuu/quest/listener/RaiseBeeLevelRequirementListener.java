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

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RaiseBeeLevelRequirementListener implements Listener {

    UserService userService;

    @EventHandler
    public void onUserStartQuest(UserStartQuestEvent event) {
        var quest = event.getQuest();
        if (!quest.getRequirements().containsKey(QuestRequirement.RAISE_BEE_LEVEL)) return;

        var user = event.getUser();
        for (var bee : user.getBees().values()) {
            if (bee == null) continue;

            var level = bee.getLevel();
            for (int i = 2; i <= level; i++)
                userService.complete(user, QuestRequirement.RAISE_BEE_LEVEL, Map.of(String.valueOf(i), 1L));
        }
    }

}
