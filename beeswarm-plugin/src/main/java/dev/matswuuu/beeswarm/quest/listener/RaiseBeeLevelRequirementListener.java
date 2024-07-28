package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RaiseBeeLevelRequirementListener implements Listener {

    @EventHandler
    public void onUserStartQuest(UserStartQuestEvent event) {
        var quest = event.getQuest();
        if (!quest.getRequirements().containsKey(QuestRequirement.RAISE_BEE_LEVEL)) return;

        var user = event.getGamePlayer();
        for (var bee : user.getBees()) {
            if (bee == null) continue;

            var level = bee.getLevel();
            for (int i = 2; i <= level; i++)
                new UserCompleteTaskEvent(user, QuestRequirement.RAISE_BEE_LEVEL, Map.of(String.valueOf(i), 1L)).callEvent();
        }
    }

}
